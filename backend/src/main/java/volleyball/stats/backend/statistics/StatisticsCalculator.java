package volleyball.stats.backend.statistics;

public final class StatisticsCalculator {

    private StatisticsCalculator() {
    }

    /** Iloraz albo null, gdy dzielnik wynosi zero (brak prób). */
    public static Double ratio(long part, long whole) {
        return whole > 0 ? (double) part / whole : null;
    }

    public static DerivedStats derive(StatTotals t) {
        return new DerivedStats(

                // skuteczność ataku: punkty / próby
                ratio(t.attackPoints(), t.attackAttempts()),

                // perfekcyjne przyjęcia / próby przyjęcia
                ratio(t.receptionExcellent(), t.receptionAttempts()),

                // perfekcyjne obrony / próby obrony
                ratio(t.digExcellent(), t.digAttempts()),

                // błędy własne: błędy ataku + błędy zagrywki + błędu bloku (błędy przyjęcia liczymy osobno)
                t.attackErrors() + t.serveErrors() + t.blockErrors());
    }
}