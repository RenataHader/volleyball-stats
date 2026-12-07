package volleyball.stats.backend.statistics;

import java.time.LocalDate;

public record PlayerBioResponse(
        LocalDate birthDate,
        Integer heightCm,
        Integer shirtNumber
) {}