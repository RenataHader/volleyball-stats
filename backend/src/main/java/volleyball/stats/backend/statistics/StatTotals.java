package volleyball.stats.backend.statistics;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;

/** Sumy statystyk (z jednego lub wielu meczów). */
public record StatTotals(
        long points,
        long attackAttempts,
        long attackPoints,
        long attackErrors,
        long blockPoints,
        long blockErrors,
        long serveAttempts,
        long aces,
        long serveErrors,
        long receptionAttempts,
        long receptionExcellent,
        long receptionErrors,
        long digAttempts,
        long digExcellent,
        long digErrors
) {
    /** Nazwy pól w kolejności deklaracji; zapytania agregujące budują z nich listę SUM(...). */
    public static final List<String> FIELDS = Arrays.stream(StatTotals.class.getRecordComponents())
            .map(RecordComponent::getName)
            .toList();

    /** Odczyt kolejnych {@link #FIELDS} z wiersza wyniku zapytania, zaczynając od {@code offset}. */
    public static StatTotals fromRow(Object[] row, int offset) {
        long[] v = new long[FIELDS.size()];
        for (int i = 0; i < v.length; i++) {
            v[i] = ((Number) row[offset + i]).longValue();
        }
        return new StatTotals(
                v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7],
                v[8], v[9], v[10], v[11], v[12], v[13], v[14]);
    }
}
