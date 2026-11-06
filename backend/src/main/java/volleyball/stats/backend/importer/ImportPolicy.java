package volleyball.stats.backend.importer;

import org.springframework.stereotype.Component;
import volleyball.stats.backend.vis.dto.VisTournamentDto;

import java.util.List;
import java.util.regex.Pattern;

@Component
public class ImportPolicy {
    private final ImportProperties props;
    private final List<Pattern> codePatterns;

    public ImportPolicy(ImportProperties props) {
        this.props = props;
        this.codePatterns = props.tournamentCodePatterns().stream().map(Pattern::compile).toList();
    }

    public boolean isSelected(VisTournamentDto t, String season) {
        return t.no() != null && t.no() > 0
                && season.equals(t.season())
                && (Integer.valueOf(1).equals(t.teamType()) || Integer.valueOf(3).equals(t.teamType()))            // reprezentacje
                && (Integer.valueOf(0).equals(t.gender()) || Integer.valueOf(1).equals(t.gender()))
                && t.code() != null
                && codePatterns.stream().anyMatch(p -> p.matcher(t.code()).matches())
                && !props.excludedTournamentIds().contains(t.no());
    }

    /** Statusy VIS 24–27 = mecz zakończony. */
    public boolean isFinished(Integer status) {
        return status != null && status >= 24 && status <= 27;
    }
}
