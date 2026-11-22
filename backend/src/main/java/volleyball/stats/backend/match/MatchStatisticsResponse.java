package volleyball.stats.backend.match;

import volleyball.stats.backend.teammatchstatistics.TeamMatchStatisticsResponse;

import java.util.List;

public record MatchStatisticsResponse(
        MatchDetailResponse match,
        List<TeamMatchStatisticsResponse> teams,
        List<PlayerMatchLine> players
) {}