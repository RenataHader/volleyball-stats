package volleyball.stats.backend.match;

import java.time.OffsetDateTime;

public record MatchSummaryResponse(
        Long id,
        Long tournamentId,
        OffsetDateTime matchDate,
        MatchStatus status,
        MatchDetailResponse.Side team1,
        MatchDetailResponse.Side team2
) {}