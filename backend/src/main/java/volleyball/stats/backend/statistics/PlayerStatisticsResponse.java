package volleyball.stats.backend.statistics;

import volleyball.stats.backend.tournamentroster.PlayerPosition;

public record PlayerStatisticsResponse(
        Long playerId,
        String name,
        String surname,
        Long teamId,
        String teamName,
        String countryCode,
        PlayerPosition position,
        long matches,
        StatTotals totals,
        DerivedStats derived
) {}