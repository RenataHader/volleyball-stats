package volleyball.stats.backend.statistics;

/** Statystyki drużyny w secie albo w meczu: ten sam kształt odpowiedzi w obu przypadkach. */
public record TeamStatLine(
        long tournamentTeamId,
        Integer opponentErrorPoints,
        StatTotals totals,
        DerivedStats derived
) {
    public static TeamStatLine of(long tournamentTeamId, StatCounters counters, Integer opponentErrorPoints) {
        var totals = counters.toTotals();
        return new TeamStatLine(tournamentTeamId, opponentErrorPoints, totals, StatisticsCalculator.derive(totals));
    }
}
