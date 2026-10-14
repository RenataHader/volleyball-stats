package volleyball.stats.backend.set;

public record MatchSetResponse(Long id,
                               Long matchId,
                               Integer setNumber,
                               Integer team1Points,
                               Integer team2Points) {
}
