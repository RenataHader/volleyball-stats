package volleyball.stats.backend.set;

import volleyball.stats.backend.statistics.PlayerStatLine;
import volleyball.stats.backend.statistics.TeamStatLine;

import java.util.List;

public record SetStatisticsResponse(
        long matchId,
        int setNumber,
        Integer team1Points,
        Integer team2Points,
        List<TeamStatLine> teams,
        List<PlayerStatLine> players
) {}
