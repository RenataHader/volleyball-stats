package volleyball.stats.backend.tournament;

import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
public class TournamentController {

    private final TournamentService tournamentService;

    @GetMapping("/{id}")
    public TournamentResponse getTournamentById(@PathVariable("id") Long id) {
        return tournamentService.getTournamentById(id);
    }

    @GetMapping
    public PagedModel<TournamentResponse> list(
            @RequestParam(required = false) @Pattern(regexp = "\\d{4}") String season,
            @RequestParam(required = false) TournamentGender gender,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return tournamentService.search(season, gender, pageable);
    }
}