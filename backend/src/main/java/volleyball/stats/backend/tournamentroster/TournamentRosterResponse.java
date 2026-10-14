package volleyball.stats.backend.tournamentroster;

public record TournamentRosterResponse(Long id,
                                       Long tournamentTeamId,
                                       Long playerId,
                                       Integer shirtNumber,
                                       String position,
                                       Integer height,
                                       Boolean captain) {
}
