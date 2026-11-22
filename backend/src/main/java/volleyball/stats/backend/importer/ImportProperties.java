package volleyball.stats.backend.importer;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.time.Year;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@ConfigurationProperties(prefix = "app.import")
public record ImportProperties(
        @DefaultValue("true") boolean enabled,
        Integer newestSeason,
        Integer oldestSeason,
        List<String> tournamentCodePatterns,
        Set<Integer> excludedTournamentIds,
        @DefaultValue("500") long requestDelayMs,
        @DefaultValue("3d") Duration correctionWindow,
        @DefaultValue("12h") Duration startupInterval
) {

    public ImportProperties {

        if (oldestSeason == null) {
            throw new IllegalArgumentException("Specify app.import.oldest-season");
        }
        if (newestSeason != null && oldestSeason > newestSeason) {
            throw new IllegalArgumentException("oldest-season must not be after newest-season");
        }
        if (tournamentCodePatterns == null || tournamentCodePatterns.isEmpty()) {
            throw new IllegalArgumentException("Specify app.import.tournament-code-patterns");
        }
        if (requestDelayMs < 0) {
            throw new IllegalArgumentException("request-delay-ms must not be negative");
        }
        if (correctionWindow.isNegative() || startupInterval.isNegative()) {
            throw new IllegalArgumentException("durations must not be negative");
        }

        tournamentCodePatterns.forEach(Pattern::compile);
        tournamentCodePatterns = List.copyOf(tournamentCodePatterns);
        excludedTournamentIds = excludedTournamentIds == null ? Set.of() : Set.copyOf(excludedTournamentIds);
    }

    public int effectiveNewestSeason() {
        return newestSeason != null ? newestSeason : Year.now().getValue();
    }
}