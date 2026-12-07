package volleyball.stats.backend.statistics;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatTotalsTest {

    @Test
    void fieldsFollowRecordDeclarationOrder() {
        assertEquals(List.of(
                "points", "attackAttempts", "attackPoints", "attackErrors",
                "blockPoints", "blockErrors",
                "serveAttempts", "aces", "serveErrors",
                "receptionAttempts", "receptionExcellent", "receptionErrors",
                "digAttempts", "digExcellent", "digErrors"), StatTotals.FIELDS);
    }

    @Test
    void fromRowReadsConsecutiveColumnsFromOffset() {
        var row = new Object[17];
        row[0] = "ignored";
        for (int i = 1; i <= 15; i++) {
            row[i] = (long) i;
        }
        row[16] = "ignored";

        var totals = StatTotals.fromRow(row, 1);

        assertEquals(1, totals.points());
        assertEquals(3, totals.attackPoints());
        assertEquals(8, totals.aces());
        assertEquals(15, totals.digErrors());
    }
}
