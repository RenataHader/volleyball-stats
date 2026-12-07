package volleyball.stats.backend.statistics;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import volleyball.stats.backend.tournamentroster.PlayerPosition;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private final StatisticsQueryRepository queries;

    public List<PlayerStatisticsResponse> getPlayerStatistics(StatisticsFilter filter) {
        validate(filter);
        return queries.playerTotals(filter).stream()
                .map(r -> new PlayerStatisticsResponse(
                        r.playerId(), r.name(), r.surname(),
                        r.teamId(), r.teamName(), r.countryCode(),
                        PlayerPosition.fromVisCode(r.positionCode()),
                        r.matches(), r.totals(), StatisticsCalculator.derive(r.totals())))
                .toList();
    }

    public List<TeamStatisticsResponse> getTeamStatistics(StatisticsFilter filter) {
        validate(filter);
        return queries.teamTotals(filter).stream()
                .map(r -> new TeamStatisticsResponse(
                        r.teamId(), r.name(), r.countryCode(), r.gender(),
                        r.matches(), r.wins(), r.losses(), r.setsWon(), r.setsLost(),
                        r.opponentErrorPoints(),
                        r.totals(), StatisticsCalculator.derive(r.totals())))
                .toList();
    }

    public List<PlayerTournamentMatchRow> getPlayerTournamentMatches(
            Long playerId, Long tournamentId, Long teamId) {
        return queries.playerTournamentMatches(playerId, tournamentId, teamId);
    }

    public PlayerBioResponse getPlayerBio(Long playerId, Long tournamentId, Long teamId) {
        return queries.playerBio(playerId, tournamentId, teamId);
    }

    private static void validate(StatisticsFilter f) {
        if (f.from() != null && f.to() != null && f.from().isAfter(f.to())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data początkowa nie może być późniejsza niż końcowa");
        }
    }
}