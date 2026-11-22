package volleyball.stats.backend.tournamentroster;

public record RosterPerson(
        Long tournamentRosterId,
        Long playerId,
        String name,
        String surname,
        Integer shirtNumber,
        String positionCode
) {}