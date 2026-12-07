package volleyball.stats.backend.statistics;

import volleyball.stats.backend.tournamentroster.PlayerPosition;
import volleyball.stats.backend.tournamentroster.RosterPerson;

import java.util.Comparator;

/**
 * Statystyki zawodnika w secie albo w meczu. {@code captain} jest znane tylko na poziomie meczu;
 * w odpowiedzi dla seta ma wartość null.
 */
public record PlayerStatLine(
        long playerId,
        long tournamentTeamId,
        String name,
        String surname,
        Integer shirtNumber,
        PlayerPosition position,
        Boolean captain,
        StatTotals totals,
        DerivedStats derived
) {
    /** Kolejność w odpowiedziach: drużyna, potem zawodnik. */
    public static final Comparator<PlayerStatLine> ORDER =
            Comparator.comparingLong(PlayerStatLine::tournamentTeamId)
                    .thenComparingLong(PlayerStatLine::playerId);

    public static PlayerStatLine of(RosterPerson person, long tournamentTeamId,
                                    StatCounters counters, Boolean captain) {
        var totals = counters.toTotals();
        return new PlayerStatLine(
                person.playerId(), tournamentTeamId, person.name(), person.surname(),
                person.shirtNumber(), PlayerPosition.fromVisCode(person.positionCode()),
                captain, totals, StatisticsCalculator.derive(totals));
    }
}
