package volleyball.stats.backend.match;

import volleyball.stats.backend.statistics.PlayerStatLine;
import volleyball.stats.backend.statistics.TeamStatLine;

import java.util.List;

public record MatchStatisticsResponse(
        MatchDetailResponse match,
        List<TeamStatLine> teams,
        List<PlayerStatLine> players
) {}
