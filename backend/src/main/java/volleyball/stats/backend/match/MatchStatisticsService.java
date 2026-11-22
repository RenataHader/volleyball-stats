package volleyball.stats.backend.match;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatistics;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatisticsRepository;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatisticsResponse;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatistics;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatisticsRepository;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatisticsResponse;
import volleyball.stats.backend.tournamentroster.PlayerPosition;
import volleyball.stats.backend.tournamentroster.RosterPerson;
import volleyball.stats.backend.tournamentroster.TournamentRosterRepository;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class MatchStatisticsService {
    private final MatchService matchService;
    private final TeamMatchStatisticsRepository teamStatisticsRepository;
    private final PlayerMatchStatisticsRepository playerStatisticsRepository;
    private final TournamentRosterRepository tournamentRosterRepository;

    public MatchStatisticsResponse getMatchStatistics(Long matchId) {
        var match = matchService.getMatchById(matchId);

        var teams = teamStatisticsRepository.findAllByMatchId(matchId).stream()
                .sorted(Comparator.comparing(TeamMatchStatistics::getTournamentTeamId))
                .map(MatchStatisticsService::toTeamStatistics)
                .toList();

        return new MatchStatisticsResponse(match, teams, getPlayerLines(matchId));
    }

    private List<PlayerMatchLine> getPlayerLines(Long matchId) {
        var rows = playerStatisticsRepository.findAllByMatchId(matchId);
        if (rows.isEmpty()) {
            return List.of();
        }

        var rosterIds = rows.stream()
                .map(PlayerMatchStatistics::getTournamentRosterId)
                .toList();

        var people = tournamentRosterRepository.findRosterPeopleByIds(rosterIds).stream()
                .collect(Collectors.toMap(RosterPerson::tournamentRosterId, Function.identity()));

        return rows.stream()
                .sorted(Comparator.comparing(PlayerMatchStatistics::getTournamentTeamId)
                        .thenComparing(PlayerMatchStatistics::getTournamentRosterId))
                .map(row -> toPlayerLine(row, people.get(row.getTournamentRosterId())))
                .toList();
    }

    private static TeamMatchStatisticsResponse toTeamStatistics(TeamMatchStatistics row) {
        return new TeamMatchStatisticsResponse(
                row.getId(), row.getMatchId(), row.getTournamentTeamId(),
                row.getPoints(), row.getAttackAttempts(), row.getAttackPoints(), row.getAttackErrors(),
                row.getBlockAttempts(), row.getBlockPoints(), row.getBlockErrors(),
                row.getServeAttempts(), row.getAces(), row.getServeErrors(),
                row.getReceptionAttempts(), row.getReceptionExcellent(), row.getReceptionErrors(),
                row.getDigAttempts(), row.getDigExcellent(), row.getDigErrors(),
                row.getOpponentErrorPoints());
    }

    private static PlayerMatchLine toPlayerLine(PlayerMatchStatistics row, RosterPerson person) {
        var statistics = new PlayerMatchStatisticsResponse(
                row.getId(), row.getMatchId(), row.getTournamentTeamId(), row.getTournamentRosterId(),
                row.getPoints(), row.getAttackAttempts(), row.getAttackPoints(), row.getAttackErrors(),
                row.getBlockAttempts(), row.getBlockPoints(), row.getBlockErrors(),
                row.getServeAttempts(), row.getAces(), row.getServeErrors(),
                row.getReceptionAttempts(), row.getReceptionExcellent(), row.getReceptionErrors(),
                row.getDigAttempts(), row.getDigExcellent(), row.getDigErrors());

        return new PlayerMatchLine(
                person.playerId(), person.name(), person.surname(), person.shirtNumber(),
                PlayerPosition.fromVisCode(person.positionCode()), row.getCaptain(), statistics);
    }
}