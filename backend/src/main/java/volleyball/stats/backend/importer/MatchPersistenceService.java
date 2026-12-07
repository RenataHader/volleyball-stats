package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import volleyball.stats.backend.match.Match;
import volleyball.stats.backend.match.MatchRepository;
import volleyball.stats.backend.match.MatchStatus;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatistics;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatisticsRepository;
import volleyball.stats.backend.set.MatchSet;
import volleyball.stats.backend.set.MatchSetRepository;
import volleyball.stats.backend.team.Team;
import volleyball.stats.backend.team.TeamGender;
import volleyball.stats.backend.team.TeamRepository;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatistics;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatisticsRepository;
import volleyball.stats.backend.tournament.Tournament;
import volleyball.stats.backend.tournament.TournamentRepository;
import volleyball.stats.backend.tournamentroster.TournamentRoster;
import volleyball.stats.backend.tournamentteam.TournamentTeam;
import volleyball.stats.backend.tournamentteam.TournamentTeamRepository;
import volleyball.stats.backend.vis.VisApiException;
import volleyball.stats.backend.vis.dto.VisLiveDto;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class MatchPersistenceService {

    private final TournamentRepository tournaments;
    private final TeamRepository teams;
    private final TournamentTeamRepository tournamentTeams;
    private final RosterImportService rosterImport;
    private final MatchRepository matches;
    private final MatchSetRepository sets;
    private final PlayerMatchStatisticsRepository playerStatistics;
    private final TeamMatchStatisticsRepository teamStatistics;
    private final LiveMatchValidator validator;
    private final SetStatisticsImporter setStatisticsImporter;

    @Transactional
    public Result save(VisLiveDto live, boolean withStatistics) {
        var tournament = tournaments.findByFivbId(live.tournament().no())
                .orElseThrow(() -> new VisApiException("Tournament has not been imported yet"));

        var teamGender = tournament.getGender().toTeamGender();
        var playerGender = tournament.getGender().toPlayerGender();

        var participants = new HashMap<Integer, TournamentTeam>();
        var rostersByTeam = new HashMap<Integer, Map<Integer, TournamentRoster>>();

        boolean hasSetPlayerStatistics = live.sets().stream()
                .anyMatch(set -> set.playerStatistics() != null
                        && !set.playerStatistics().isEmpty());

        boolean saveRosters = withStatistics
                || (hasSetPlayerStatistics && validator.hasValidRoster(live));

        for (var sourceTeam : live.teams()) {
            var participation = saveParticipation(tournament, teamGender, sourceTeam);
            participants.put(sourceTeam.no(), participation);

            if (saveRosters) {
                var roster = rosterImport.savePlayers(
                        participation.getId(), playerGender, sourceTeam);
                rostersByTeam.put(sourceTeam.no(), roster.rosterByPlayerNo());
            }
        }

        var sourceMatch = live.match();
        var teamA = participants.get(sourceMatch.noTeamA());
        var teamB = participants.get(sourceMatch.noTeamB());

        var existing = matches.findByFivbId(sourceMatch.no());
        var match = existing.isPresent()
                ? updateMatch(existing.get(), tournament, teamA, teamB, sourceMatch)
                : matches.save(newMatch(tournament, teamA, teamB, sourceMatch));

        saveSets(match.getId(), live.sets(), participants, rostersByTeam);

        if (withStatistics) {
            savePlayerStatistics(match.getId(), live, participants, rostersByTeam);
            saveTeamStatistics(match.getId(), sourceMatch, participants);
        }

        return new Result(match.getId(), existing.isEmpty());
    }

    private TournamentTeam saveParticipation(Tournament tournament, TeamGender gender, VisLiveDto.TeamDto source) {
        var team = teams.findByCountryCodeAndGender(source.code(), gender)
                .orElseGet(() -> teams.save(new Team(source.name().strip(), gender, source.code())));

        var participation = tournamentTeams.findByFivbId(source.no()).orElse(null);

        if (participation == null) {
            return tournamentTeams.save(new TournamentTeam(tournament.getId(), team.getId(), source.no()));
        }

        if (!participation.getTournamentId().equals(tournament.getId())
                || !participation.getTeamId().equals(team.getId())) {
            throw new VisApiException("Tournament team conflicts with existing data");
        }

        return participation;
    }

    private Match newMatch(Tournament tournament, TournamentTeam teamA, TournamentTeam teamB,
                           VisLiveDto.MatchDto source) {
        var details = source.volleyballMatch();

        return new Match(
                tournament.getId(),
                teamA.getId(),
                teamB.getId(),
                matchDate(source),
                details.city(),
                details.hall(),
                source.matchPointsA(),
                source.matchPointsB(),
                MatchStatus.FINISHED,
                source.no());
    }

    private Match updateMatch(Match match, Tournament tournament, TournamentTeam teamA, TournamentTeam teamB,
                              VisLiveDto.MatchDto source) {
        if (!match.getTournamentId().equals(tournament.getId())
                || !match.getTournamentTeam1Id().equals(teamA.getId())
                || !match.getTournamentTeam2Id().equals(teamB.getId())) {
            throw new VisApiException("Existing match has different participants or tournament");
        }

        var details = source.volleyballMatch();

        match.updateResult(
                matchDate(source),
                details.city(),
                details.hall(),
                source.matchPointsA(),
                source.matchPointsB(),
                MatchStatus.FINISHED);

        return match;
    }

    private OffsetDateTime matchDate(VisLiveDto.MatchDto source) {
        var date = source.volleyballMatch().dateTimeUtc() != null
                ? source.volleyballMatch().dateTimeUtc()
                : source.beginDateTime();

        if (date == null) {
            throw new VisApiException("Missing match date");
        }

        return date;
    }

    private void saveSets(
            Long matchId,
            List<VisLiveDto.SetDto> source,
            Map<Integer, TournamentTeam> participants,
            Map<Integer, Map<Integer, TournamentRoster>> rostersByTeam
    ) {
        var upserter = new Upserter<>(sets, sets.findAllByMatchId(matchId), MatchSet::getSetNumber);

        for (var sourceSet : source) {
            var set = upserter.upsert(
                    sourceSet.no(),
                    () -> new MatchSet(matchId, sourceSet.no(), sourceSet.pointsTeamA(), sourceSet.pointsTeamB()),
                    current -> current.updatePoints(sourceSet.pointsTeamA(), sourceSet.pointsTeamB()));

            setStatisticsImporter.save(set.getId(), sourceSet, participants, rostersByTeam);
        }

        upserter.deleteUntouched();
    }

    private void savePlayerStatistics(Long matchId,
                                      VisLiveDto live,
                                      Map<Integer, TournamentTeam> participants,
                                      Map<Integer, Map<Integer, TournamentRoster>> rostersByTeam) {
        var captains = live.teams().stream()
                .flatMap(team -> team.players().stream())
                .collect(Collectors.toMap(
                        VisLiveDto.PlayerDto::no,
                        player -> Boolean.TRUE.equals(player.isCaptain())));

        var upserter = new Upserter<>(
                playerStatistics, playerStatistics.findAllByMatchId(matchId),
                PlayerMatchStatistics::getTournamentRosterId);

        for (var source : live.match().playerStatistics()) {
            var roster = rostersByTeam.getOrDefault(source.noTeam(), Map.of()).get(source.noPlayer());

            if (roster == null) {
                throw new VisApiException("Statistics reference an unknown registration");
            }

            var teamId = participants.get(source.noTeam()).getId();
            var counters = VisStatisticsMapper.counters(source, source.totalPoints());
            var captain = captains.get(source.noPlayer());

            upserter.upsert(
                    roster.getId(),
                    () -> new PlayerMatchStatistics(matchId, teamId, roster.getId(), counters, captain),
                    current -> current.update(counters, captain));
        }

        upserter.deleteUntouched();
    }

    private void saveTeamStatistics(Long matchId,
                                    VisLiveDto.MatchDto sourceMatch,
                                    Map<Integer, TournamentTeam> participants) {
        var upserter = new Upserter<>(
                teamStatistics, teamStatistics.findAllByMatchId(matchId),
                TeamMatchStatistics::getTournamentTeamId);

        for (var source : sourceMatch.teamStatistics()) {
            var teamId = participants.get(source.noTeam()).getId();
            var counters = VisStatisticsMapper.counters(source, source.teamTotalPoints());
            var opponentErrors = source.opponentErrors();

            upserter.upsert(
                    teamId,
                    () -> new TeamMatchStatistics(matchId, teamId, counters, opponentErrors),
                    current -> current.update(counters, opponentErrors));
        }

        upserter.deleteUntouched();
    }

    public record Result(Long matchId, boolean matchCreated) {}
}