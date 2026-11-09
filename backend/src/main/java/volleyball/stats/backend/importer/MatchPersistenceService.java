package volleyball.stats.backend.importer;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import volleyball.stats.backend.match.Match;
import volleyball.stats.backend.match.MatchRepository;
import volleyball.stats.backend.player.PlayerRepository;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatistics;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatisticsRepository;
import volleyball.stats.backend.set.MatchSet;
import volleyball.stats.backend.set.MatchSetRepository;
import volleyball.stats.backend.team.Team;
import volleyball.stats.backend.team.TeamRepository;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatistics;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatisticsRepository;
import volleyball.stats.backend.tournament.TournamentRepository;
import volleyball.stats.backend.tournamentroster.TournamentRosterRepository;
import volleyball.stats.backend.tournamentteam.TournamentTeam;
import volleyball.stats.backend.tournamentteam.TournamentTeamRepository;
import volleyball.stats.backend.vis.VisApiException;
import volleyball.stats.backend.vis.dto.VisLiveDto;

import java.util.HashMap;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class MatchPersistenceService {

    private final EntityManager entityManager;
    private final LiveMatchValidator validator;

    private final TournamentRepository tournaments;

    private final TeamRepository teams;
    private final TournamentTeamRepository tournamentTeams;

    private final RosterImportService rosterImport;
    private final PlayerRepository players;
    private final TournamentRosterRepository rosters;

    private final MatchRepository matches;
    private final MatchSetRepository sets;

    private final PlayerMatchStatisticsRepository playerStatistics;
    private final TeamMatchStatisticsRepository teamStatistics;

    @Transactional
    public Result save(VisLiveDto live) {
        validator.validate(live);

        /*
         * Blokada transakcyjna PostgreSQL.
         * Kolejne wywołania tego importera zapisują dane po kolei,
         * aby równocześnie nie tworzyć tych samych drużyn i zawodników.
         * Blokada zwalnia się przy zakończeniu transakcji.
         */
        entityManager.createNativeQuery("select 1 from pg_advisory_xact_lock(741021, 1)").getSingleResult();

        // 1. Turniej zapisany wcześniej z katalogu sezonu

        var tournament = tournaments
                .findByFivbId(live.tournament().no())
                .orElseThrow(() -> new VisApiException(
                        "Tournament has not been imported yet"
                ));

        var gender = tournament.getGender().toTeamGender();
        var playerGender = tournament.getGender().toPlayerGender();

        // Klucz: numer drużyny turniejowej w VIS.
        var participants = new HashMap<Integer, TournamentTeam>();
        var captainsByPlayerNo = new HashMap<Integer, Boolean>();

        int playersCreated = 0;
        int registrationsCreated = 0;

        // 2. Drużyny, uczestnictwa i zawodnicy

        for (var sourceTeam : live.teams()) {
            var team = teams.findByCountryCodeAndGender(
                    sourceTeam.code(),
                    gender
            ).orElse(null);

            if (team == null) {
                team = teams.save(new Team(
                        sourceTeam.name().strip(),
                        gender,
                        sourceTeam.code(),
                        null));
            }

            var participation = tournamentTeams.findByFivbId(sourceTeam.no()).orElse(null);

            if (participation == null) {
                participation = tournamentTeams.save(
                        new TournamentTeam(tournament.getId(), team.getId(), sourceTeam.no()));
            } else if (
                    !participation.getTournamentId()
                            .equals(tournament.getId())
                            || !participation.getTeamId()
                            .equals(team.getId())
            ) {
                throw new VisApiException("Tournament team conflicts with existing data");
            }

            participants.put(sourceTeam.no(), participation);

            var rosterResult = rosterImport.savePlayers(
                    participation.getId(),
                    playerGender,
                    sourceTeam);

            for (var sourcePlayer : sourceTeam.players()) {
                captainsByPlayerNo.put(sourcePlayer.no(), sourcePlayer.isCaptain());
            }

            playersCreated += rosterResult.playersCreated();
            registrationsCreated += rosterResult.registrationsCreated();
        }

        // 3. Mecz

        var sourceMatch = live.match();
        var matchDetails = sourceMatch.volleyballMatch();

        var teamA = participants.get(sourceMatch.noTeamA());
        var teamB = participants.get(sourceMatch.noTeamB());

        var matchDate = matchDetails.dateTimeUtc() != null
                ? matchDetails.dateTimeUtc()
                : sourceMatch.beginDateTime();

        if (matchDate == null) {
            throw new VisApiException("Missing match date");
        }

        var match = matches.findByFivbId(sourceMatch.no()).orElse(null);

        boolean matchCreated = match == null;

        if (matchCreated) {
            match = matches.save(new Match(
                    tournament.getId(),
                    teamA.getId(),
                    teamB.getId(),
                    matchDate,
                    matchDetails.city(),
                    matchDetails.hall(),
                    sourceMatch.matchPointsA(),
                    sourceMatch.matchPointsB(),
                    "FINISHED",
                    sourceMatch.no()
            ));
        } else {
            if (!match.getTournamentId().equals(tournament.getId())
                    || !match.getTournamentTeam1Id().equals(teamA.getId())
                    || !match.getTournamentTeam2Id().equals(teamB.getId())) {
                throw new VisApiException("Existing match has different participants " + "or tournament");
            }

            match.updateResult(
                    matchDate,
                    matchDetails.city(),
                    matchDetails.hall(),
                    sourceMatch.matchPointsA(),
                    sourceMatch.matchPointsB(),
                    "FINISHED"
            );
        }

        Long matchId = match.getId();

        // 4. Sety

        var incomingSetNumbers = new HashSet<Integer>();

        for (var sourceSet : live.sets()) {
            incomingSetNumbers.add(sourceSet.no());

            var existing = sets.findByMatchIdAndSetNumber(matchId, sourceSet.no());

            if (existing.isPresent()) {
                existing.get().updatePoints(
                        sourceSet.pointsTeamA(),
                        sourceSet.pointsTeamB()
                );
            } else {
                sets.save(new MatchSet(
                        matchId,
                        sourceSet.no(),
                        sourceSet.pointsTeamA(),
                        sourceSet.pointsTeamB()
                ));
            }
        }

        // Obsługa ewentualnej korekty pełnego wyniku przez źródło.
        for (var existing : sets.findAllByMatchId(matchId)) {
            if (!incomingSetNumbers.contains(existing.getSetNumber())) {
                sets.delete(existing);
            }
        }

        // 5. Statystyki zawodników

        var incomingRosterIds = new HashSet<Long>();

        for (var source : sourceMatch.playerStatistics()) {
            var participation = participants.get(source.noTeam());

            var player = players.findByFivbId(source.noPlayer()).orElseThrow(() -> new VisApiException("Statistics reference an unknown player"));

            var roster = rosters.findByTournamentTeamIdAndPlayerId(participation.getId(), player.getId())
                    .orElseThrow(() -> new VisApiException("Statistics reference an unknown registration"));

            incomingRosterIds.add(roster.getId());

            var incoming = toPlayerStatistics(
                    matchId,
                    participation.getId(),
                    roster.getId(),
                    source,
                    captainsByPlayerNo.get(source.noPlayer())
            );

            var existing = playerStatistics
                    .findByMatchIdAndTournamentRosterId(
                            matchId,
                            roster.getId()
                    );

            if (existing.isPresent())
                existing.get().updateValues(incoming);
            else
                playerStatistics.save(incoming);

        }

        /*
         * Walidator wymaga pełnego składu i statystyk.
         * Jeśli źródło poprawi skład, usuwamy tylko nieaktualne
         * statystyki tego meczu. Zgłoszenia turniejowe pozostają.
         */
        for (var existing :
                playerStatistics.findAllByMatchId(matchId)) {
            if (!incomingRosterIds.contains(existing.getTournamentRosterId()))
                playerStatistics.delete(existing);

        }

        // 6. Statystyki drużyn

        for (var source : sourceMatch.teamStatistics()) {
            var participation = participants.get(source.noTeam());

            var incoming = toTeamStatistics(matchId, participation.getId(), source);

            var existing = teamStatistics.findByMatchIdAndTournamentTeamId(matchId, participation.getId());

            if (existing.isPresent())
                existing.get().updateValues(incoming);
            else
                teamStatistics.save(incoming);

        }

        entityManager.flush();

        return new Result(
                sourceMatch.no(),
                matchId,
                matchCreated,
                playersCreated,
                registrationsCreated,
                live.sets().size(),
                sourceMatch.playerStatistics().size(),
                sourceMatch.teamStatistics().size()
        );
    }

    private PlayerMatchStatistics toPlayerStatistics(
            Long matchId,
            Long tournamentTeamId,
            Long tournamentRosterId,
            VisLiveDto.StatisticsDto source,
            Boolean captain
    ) {
        return new PlayerMatchStatistics(
                matchId,
                tournamentTeamId,
                tournamentRosterId,
                source.totalPoints(),
                source.spikeTotalAttempts(),
                source.spikePoint(),
                source.spikeFault(),
                source.blockTotalAttempts(),
                source.blockPoint(),
                source.blockFault(),
                source.serveTotalAttempts(),
                source.servePoint(),
                source.serveFault(),
                source.receptionTotalAttempts(),
                source.receptionExcellent(),
                source.receptionFault(),
                source.digTotalAttempts(),
                source.digExcellent(),
                source.digFault(),
                captain
        );
    }

    private TeamMatchStatistics toTeamStatistics(
            Long matchId,
            Long tournamentTeamId,
            VisLiveDto.StatisticsDto source
    ) {
        return new TeamMatchStatistics(
                matchId,
                tournamentTeamId,
                source.teamTotalPoints(),
                source.spikeTotalAttempts(),
                source.spikePoint(),
                source.spikeFault(),
                source.blockTotalAttempts(),
                source.blockPoint(),
                source.blockFault(),
                source.serveTotalAttempts(),
                source.servePoint(),
                source.serveFault(),
                source.receptionTotalAttempts(),
                source.receptionExcellent(),
                source.receptionFault(),
                source.digTotalAttempts(),
                source.digExcellent(),
                source.digFault(),
                source.opponentErrors()
        );
    }

    public record Result(
            int fivbMatchId,
            Long matchId,
            boolean matchCreated,
            int playersCreated,
            int registrationsCreated,
            int setsProcessed,
            int playerStatisticsProcessed,
            int teamStatisticsProcessed
    ) {}
}