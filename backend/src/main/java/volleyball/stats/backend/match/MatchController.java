package volleyball.stats.backend.match;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MatchController {
    private final MatchService matchService;
    private final MatchStatisticsService matchStatisticsService;

    @GetMapping("/tournaments/{tournamentId}/matches")
    public List<MatchSummaryResponse> getTournamentMatches(@PathVariable Long tournamentId) {
        return matchService.getTournamentMatches(tournamentId);
    }

    @GetMapping("/matches/{matchId}")
    public MatchDetailResponse getMatch(@PathVariable Long matchId) {
        return matchService.getMatchById(matchId);
    }

    @GetMapping("/matches/{matchId}/statistics")
    public MatchStatisticsResponse getMatchStatistics(@PathVariable Long matchId) {
        return matchStatisticsService.getMatchStatistics(matchId);
    }
}