package volleyball.stats.backend.match;

import java.time.OffsetDateTime;
import java.util.List;

public record MatchDetailResponse(
        Long id,
        Long tournamentId,
        OffsetDateTime matchDate,
        MatchStatus status,
        String city,
        String venue,
        Side team1,
        Side team2,
        List<SetScore> sets
) {
    public record Side(
            Long tournamentTeamId,
            Long teamId,
            String name,
            String countryCode,
            Integer setsWon
    ) {}

    public record SetScore(
            Integer setNumber,
            Integer team1Points,
            Integer team2Points
    ) {}
}