package volleyball.stats.backend.team;

public record TeamResponse(Long id,
                           String name,
                           TeamGender gender,
                           String countryCode,
                           String confederation) {
}
