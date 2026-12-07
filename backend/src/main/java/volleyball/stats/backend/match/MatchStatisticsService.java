package volleyball.stats.backend.match;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatistics;
import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatisticsRepository;
import volleyball.stats.backend.statistics.PlayerStatLine;
import volleyball.stats.backend.statistics.TeamStatLine;
import volleyball.stats.backend.teammatchstatistics.TeamMatchStatisticsRepository;
import volleyball.stats.backend.tournamentroster.TournamentRosterRepository;

import java.util.Comparator;
import java.util.List;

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
                .map(row -> TeamStatLine.of(
                        row.getTournamentTeamId(), row.getCounters(), row.getOpponentErrorPoints()))
                .sorted(Comparator.comparingLong(TeamStatLine::tournamentTeamId))
                .toList();

        return new MatchStatisticsResponse(match, teams, getPlayerLines(matchId));
    }

    private List<PlayerStatLine> getPlayerLines(Long matchId) {
        // Zwracamy również zawodników z zerowymi statystykami, aby pokazać skład meczu.
        var rows = playerStatisticsRepository.findAllByMatchId(matchId);

        if (rows.isEmpty()) {
            return List.of();
        }

        var people = tournamentRosterRepository.mapRosterPeopleByIds(
                rows.stream().map(PlayerMatchStatistics::getTournamentRosterId).toList());

        return rows.stream()
                .map(row -> PlayerStatLine.of(
                        people.get(row.getTournamentRosterId()),
                        row.getTournamentTeamId(), row.getCounters(), row.getCaptain()))
                .sorted(PlayerStatLine.ORDER)
                .toList();
    }
}
