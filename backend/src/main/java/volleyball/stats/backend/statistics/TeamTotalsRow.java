package volleyball.stats.backend.statistics;

import volleyball.stats.backend.team.TeamGender;

public record TeamTotalsRow(
        Long teamId,
        String name,
        String countryCode,
        TeamGender gender,
        Long matches,
        Long wins,
        Long losses,
        Long setsWon,
        Long setsLost,
        Long opponentErrorPoints,
        StatTotals totals
) {}
