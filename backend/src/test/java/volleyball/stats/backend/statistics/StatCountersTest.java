package volleyball.stats.backend.statistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatCountersTest {

    @Test
    void missingValuesBecomeZeroInTotals() {
        var totals = StatCounters.builder().points(7).aces(2).build().toTotals();

        assertEquals(7, totals.points());
        assertEquals(2, totals.aces());
        assertEquals(0, totals.digAttempts());
    }

    @Test
    void detectsNegativeValues() {
        assertTrue(StatCounters.builder().digErrors(-1).build().hasNegativeValues());
        assertFalse(StatCounters.builder().digErrors(0).build().hasNegativeValues());
        assertFalse(StatCounters.empty().hasNegativeValues());
    }
}
