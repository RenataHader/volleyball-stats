package volleyball.stats.backend.statistics;

import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/players")
    public List<PlayerStatisticsResponse> players(@ParameterObject StatisticsFilter filter) {
        return statisticsService.getPlayerStatistics(filter);
    }

    @GetMapping("/teams")
    public List<TeamStatisticsResponse> teams(@ParameterObject StatisticsFilter filter) {
        return statisticsService.getTeamStatistics(filter);
    }

    @GetMapping("/players/{playerId}/matches")
    public List<PlayerTournamentMatchRow> playerTournamentMatches(
            @PathVariable("playerId") Long playerId,
            @RequestParam("tournamentId") Long tournamentId,
            @RequestParam("teamId") Long teamId) {
        return statisticsService.getPlayerTournamentMatches(playerId, tournamentId, teamId);
    }

    @GetMapping("/players/{playerId}/bio")
    public PlayerBioResponse playerBio(
            @PathVariable("playerId") Long playerId,
            @RequestParam(value = "tournamentId", required = false) Long tournamentId,
            @RequestParam(value = "teamId", required = false) Long teamId) {
        return statisticsService.getPlayerBio(playerId, tournamentId, teamId);
    }
}