package volleyball.stats.backend.player;

import java.time.LocalDate;

public record PlayerResponse(Long id,
                             String name,
                             String surname,
                             LocalDate birthDate,
                             PlayerGender gender,
                             String nationality) {
}
