package volleyball.stats.backend.statistics;

public record PlayerTotalsRow(
        Long playerId,
        String name,
        String surname,
        Long teamId,
        String teamName,
        String countryCode,
        String positionCode,
        Long matches,
        StatTotals totals
) {}
