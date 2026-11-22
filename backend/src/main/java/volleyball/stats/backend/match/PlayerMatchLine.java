package volleyball.stats.backend.match;

import volleyball.stats.backend.playermatchstatistics.PlayerMatchStatisticsResponse;
import volleyball.stats.backend.tournamentroster.PlayerPosition;

public record PlayerMatchLine(
        Long playerId,
        String name,
        String surname,
        Integer shirtNumber,
        PlayerPosition position,
        Boolean captain,
        PlayerMatchStatisticsResponse statistics
) {}