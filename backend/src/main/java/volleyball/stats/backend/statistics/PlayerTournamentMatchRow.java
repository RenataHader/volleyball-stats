package volleyball.stats.backend.statistics;

import java.time.OffsetDateTime;

public record PlayerTournamentMatchRow(
        Long matchId,
        OffsetDateTime matchDate,
        String opponentName,
        Long points,
        Long attackPoints,
        Long attackAttempts,
        Long blockPoints,
        Long aces
) {}