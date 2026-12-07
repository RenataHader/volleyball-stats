package volleyball.stats.backend.statistics;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.stream.Stream;

/**
 * Liczniki statystyk jednego zawodnika lub jednej drużyny (w secie albo w meczu).
 * Jeden wspólny zestaw kolumn dla wszystkich czterech tabel statystyk.
 */
@Embeddable
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StatCounters {
    private Integer points;
    private Integer attackAttempts;
    private Integer attackPoints;
    private Integer attackErrors;
    private Integer blockAttempts;
    private Integer blockPoints;
    private Integer blockErrors;
    private Integer serveAttempts;
    private Integer aces;
    private Integer serveErrors;
    private Integer receptionAttempts;
    private Integer receptionExcellent;
    private Integer receptionErrors;
    private Integer digAttempts;
    private Integer digExcellent;
    private Integer digErrors;

    /** Hibernate zwraca null, gdy wszystkie kolumny są puste; encje używają tego jako zamiennika. */
    public static StatCounters empty() {
        return new StatCounters();
    }

    public boolean hasNegativeValues() {
        return Stream.of(
                points, attackAttempts, attackPoints, attackErrors,
                blockAttempts, blockPoints, blockErrors,
                serveAttempts, aces, serveErrors,
                receptionAttempts, receptionExcellent, receptionErrors,
                digAttempts, digExcellent, digErrors
        ).anyMatch(value -> value != null && value < 0);
    }

    public StatTotals toTotals() {
        return new StatTotals(
                zeroIfNull(points),
                zeroIfNull(attackAttempts), zeroIfNull(attackPoints), zeroIfNull(attackErrors),
                zeroIfNull(blockPoints), zeroIfNull(blockErrors),
                zeroIfNull(serveAttempts), zeroIfNull(aces), zeroIfNull(serveErrors),
                zeroIfNull(receptionAttempts), zeroIfNull(receptionExcellent), zeroIfNull(receptionErrors),
                zeroIfNull(digAttempts), zeroIfNull(digExcellent), zeroIfNull(digErrors)
        );
    }

    private static int zeroIfNull(Integer value) {
        return value == null ? 0 : value;
    }
}
