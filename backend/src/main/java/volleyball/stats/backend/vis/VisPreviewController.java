package volleyball.stats.backend.vis;

import jakarta.validation.constraints.Positive;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import volleyball.stats.backend.vis.dto.VisLiveDto;
import jakarta.validation.constraints.Pattern;
import volleyball.stats.backend.vis.dto.VisTournamentDto;

import java.util.List;

@Profile("dev")
@RestController
@RequestMapping("/api/dev/vis")
public class VisPreviewController {

    private final VisClient client;

    public VisPreviewController(VisClient client) {
        this.client = client;
    }

    @GetMapping("/matches/{matchNo}")
    public VisLiveDto getMatch(
            @PathVariable @Positive int matchNo
    ) {
        return client.getLive(matchNo);
    }

    @GetMapping("/tournaments")
    public List<VisTournamentDto> tournaments(
            @RequestParam
            @Pattern(regexp = "[0-9]{4}")
            String season
    ) {
        return client.getTournaments(season);
    }
}