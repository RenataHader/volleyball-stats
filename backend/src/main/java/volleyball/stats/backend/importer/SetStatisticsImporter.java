package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import volleyball.stats.backend.set.PlayerSetStatistics;
import volleyball.stats.backend.set.PlayerSetStatisticsRepository;
import volleyball.stats.backend.set.TeamSetStatistics;
import volleyball.stats.backend.set.TeamSetStatisticsRepository;
import volleyball.stats.backend.tournamentroster.TournamentRoster;
import volleyball.stats.backend.tournamentteam.TournamentTeam;
import volleyball.stats.backend.vis.dto.VisLiveDto.SetDto;
import volleyball.stats.backend.vis.dto.VisLiveDto.StatisticsDto;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SetStatisticsImporter {
    private final PlayerSetStatisticsRepository players;
    private final TeamSetStatisticsRepository teams;

    public void save(
            Long setId,
            SetDto source,
            Map<Integer, TournamentTeam> participants,
            Map<Integer, Map<Integer, TournamentRoster>> rostersByTeam
    ) {
        if (source.teamStatistics() != null && !source.teamStatistics().isEmpty()) {
            saveTeams(setId, source.teamStatistics(), participants);
        }

        if (source.playerStatistics() != null && !source.playerStatistics().isEmpty()
                && !rostersByTeam.isEmpty()) {
            savePlayers(setId, source.playerStatistics(), rostersByTeam);
        }
    }

    private void saveTeams(
            Long setId,
            List<StatisticsDto> source,
            Map<Integer, TournamentTeam> participants
    ) {
        var upserter = new Upserter<>(
                teams, teams.findAllByMatchSetId(setId), TeamSetStatistics::getTournamentTeamId);

        for (var stats : source) {
            var team = stats == null || stats.noTeam() == null
                    ? null : participants.get(stats.noTeam());

            if (team == null) {
                log.warn("Skipping statistics of unknown team in set {}", setId);
                continue;
            }

            var counters = VisStatisticsMapper.setCounters(stats);
            var opponentErrors = stats.opponentErrors();

            if (counters.hasNegativeValues() || (opponentErrors != null && opponentErrors < 0)) {
                log.warn("Skipping invalid team counters in set {}", setId);
                continue;
            }

            upserter.upsert(
                    team.getId(),
                    () -> new TeamSetStatistics(setId, team.getId(), counters, opponentErrors),
                    current -> current.update(counters, opponentErrors));
        }
    }

    private void savePlayers(
            Long setId,
            List<StatisticsDto> source,
            Map<Integer, Map<Integer, TournamentRoster>> rostersByTeam
    ) {
        var upserter = new Upserter<>(
                players, players.findAllByMatchSetId(setId), PlayerSetStatistics::getTournamentRosterId);

        for (var stats : source) {
            if (stats == null || stats.noTeam() == null || stats.noPlayer() == null) {
                log.warn("Skipping player statistics without identifiers in set {}", setId);
                continue;
            }

            var roster = rostersByTeam
                    .getOrDefault(stats.noTeam(), Map.of())
                    .get(stats.noPlayer());

            if (roster == null) {
                log.warn("Skipping player outside the match roster in set {}", setId);
                continue;
            }

            var counters = VisStatisticsMapper.setCounters(stats);

            if (counters.hasNegativeValues()) {
                log.warn("Skipping invalid player counters in set {}", setId);
                continue;
            }

            upserter.upsert(
                    roster.getId(),
                    () -> new PlayerSetStatistics(
                            setId, roster.getTournamentTeamId(), roster.getId(), counters),
                    current -> current.update(counters));
        }
    }
}
