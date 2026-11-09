package volleyball.stats.backend.importer;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@ConfigurationProperties(prefix = "app.import")
public record ImportProperties(
        Integer newestSeason,
        Integer oldestSeason,
        List<String> tournamentCodePatterns,
        Set<Integer> excludedTournamentIds,
        @DefaultValue("500") long requestDelayMs
) {

    public ImportProperties {
        if (newestSeason == null || oldestSeason == null) {
            throw new IllegalArgumentException("Specify app.import.newest-season and app.import.oldest-season");
        }

        if (oldestSeason > newestSeason)
            throw new IllegalArgumentException("oldest-season must not be after newest-season");

        if (tournamentCodePatterns == null || tournamentCodePatterns.isEmpty())
            throw new IllegalArgumentException("Specify app.import.tournament-code-patterns");

        tournamentCodePatterns.forEach(Pattern::compile);

        if (requestDelayMs < 0)
            throw new IllegalArgumentException("request-delay-ms must not be negative");

        tournamentCodePatterns = List.copyOf(tournamentCodePatterns);
        excludedTournamentIds = excludedTournamentIds == null ? Set.of() : Set.copyOf(excludedTournamentIds);
    }
}