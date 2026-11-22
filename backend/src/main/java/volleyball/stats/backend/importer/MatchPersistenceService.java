package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import volleyball.stats.backend.match.Match;
import volleyball.stats.backend.match.MatchRepository;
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
import java.util.function.Function;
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

    @Transactional
    public Result save(VisLiveDto live, boolean withStatistics) {
        var tournament = tournaments.findByFivbId(live.tournament().no())
                .orElseThrow(() -> new VisApiException("Tournament has not been imported yet"));

        var teamGender = tournament.getGender().toTeamGender();
        var playerGender = tournament.getGender().toPlayerGender();

        var participants = new HashMap<Integer, TournamentTeam>();
        var rostersByTeam = new HashMap<Integer, Map<Integer, TournamentRoster>>();

        for (var sourceTeam : live.teams()) {
            var participation = saveParticipation(tournament, teamGender, sourceTeam);
            participants.put(sourceTeam.no(), participation);

            if (withStatistics) {                    // składy tylko, gdy statystyki są użyteczne
                rostersByTeam.put(sourceTeam.no(),
                        rosterImport.savePlayers(participation.getId(), playerGender, sourceTeam).rosterByPlayerNo());
            }
        }

        var sourceMatch = live.match();
        var teamA = participants.get(sourceMatch.noTeamA());
        var teamB = participants.get(sourceMatch.noTeamB());

        var existing = matches.findByFivbId(sourceMatch.no());
        var match = existing.isPresent()
                ? updateMatch(existing.get(), tournament, teamA, teamB, sourceMatch)
                : matches.save(newMatch(tournament, teamA, teamB, sourceMatch));

        saveSets(match.getId(), live.sets());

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
                Match.STATUS_FINISHED,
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
                Match.STATUS_FINISHED);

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

    private void saveSets(Long matchId, List<VisLiveDto.SetDto> source) {
        var existing = sets.findAllByMatchId(matchId).stream()
                .collect(Collectors.toMap(MatchSet::getSetNumber, Function.identity()));

        for (var sourceSet : source) {
            var current = existing.remove(sourceSet.no());

            if (current != null) {
                current.updatePoints(sourceSet.pointsTeamA(), sourceSet.pointsTeamB());
            } else {
                sets.save(new MatchSet(matchId, sourceSet.no(), sourceSet.pointsTeamA(), sourceSet.pointsTeamB()));
            }
        }

        sets.deleteAll(existing.values());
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

        var existing = playerStatistics.findAllByMatchId(matchId).stream()
                .collect(Collectors.toMap(PlayerMatchStatistics::getTournamentRosterId, Function.identity()));

        for (var source : live.match().playerStatistics()) {
            var roster = rostersByTeam.get(source.noTeam()).get(source.noPlayer());

            if (roster == null) {
                throw new VisApiException("Statistics reference an unknown registration");
            }

            var incoming = new PlayerMatchStatistics(
                    matchId,
                    participants.get(source.noTeam()).getId(),
                    roster.getId(),
                    source.totalPoints(),
                    source.spikeTotalAttempts(), source.spikePoint(), source.spikeFault(),
                    source.blockTotalAttempts(), source.blockPoint(), source.blockFault(),
                    source.serveTotalAttempts(), source.servePoint(), source.serveFault(),
                    source.receptionTotalAttempts(), source.receptionExcellent(), source.receptionFault(),
                    source.digTotalAttempts(), source.digExcellent(), source.digFault(),
                    captains.get(source.noPlayer()));

            var current = existing.remove(roster.getId());

            if (current != null) {
                current.updateValues(incoming);
            } else {
                playerStatistics.save(incoming);
            }
        }

        playerStatistics.deleteAll(existing.values());
    }

    private void saveTeamStatistics(Long matchId,
                                    VisLiveDto.MatchDto sourceMatch,
                                    Map<Integer, TournamentTeam> participants) {
        var existing = teamStatistics.findAllByMatchId(matchId).stream()
                .collect(Collectors.toMap(TeamMatchStatistics::getTournamentTeamId, Function.identity()));

        for (var source : sourceMatch.teamStatistics()) {
            var teamId = participants.get(source.noTeam()).getId();

            var incoming = new TeamMatchStatistics(
                    matchId,
                    teamId,
                    source.teamTotalPoints(),
                    source.spikeTotalAttempts(), source.spikePoint(), source.spikeFault(),
                    source.blockTotalAttempts(), source.blockPoint(), source.blockFault(),
                    source.serveTotalAttempts(), source.servePoint(), source.serveFault(),
                    source.receptionTotalAttempts(), source.receptionExcellent(), source.receptionFault(),
                    source.digTotalAttempts(), source.digExcellent(), source.digFault(),
                    source.opponentErrors());

            var current = existing.remove(teamId);

            if (current != null) {
                current.updateValues(incoming);
            } else {
                teamStatistics.save(incoming);
            }
        }

        teamStatistics.deleteAll(existing.values());
    }

    public record Result(Long matchId, boolean matchCreated) {}
}