package volleyball.stats.backend.match;

import java.time.OffsetDateTime;

public record MatchResponse(Long id,
                            OffsetDateTime  matchDate,
                            String city,
                            String venue,
                            Integer team1Sets,
                            Integer team2Sets,
                            String status) {
}
