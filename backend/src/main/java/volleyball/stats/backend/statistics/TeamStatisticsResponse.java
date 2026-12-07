package volleyball.stats.backend.statistics;

import volleyball.stats.backend.team.TeamGender;

public record TeamStatisticsResponse(
        Long teamId,
        String name,
        String countryCode,
        TeamGender gender,
        long matches,
        long wins,
        long losses,
        long setsWon,
        long setsLost,
        long opponentErrorPoints,
        StatTotals totals,
        DerivedStats derived
) {}