package volleyball.stats.backend.set;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import volleyball.stats.backend.statistics.PlayerStatLine;
import volleyball.stats.backend.statistics.TeamStatLine;
import volleyball.stats.backend.tournamentroster.TournamentRosterRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class SetStatisticsService {
    private final MatchSetRepository sets;
    private final TeamSetStatisticsRepository teams;
    private final PlayerSetStatisticsRepository players;
    private final TournamentRosterRepository rosters;

    public SetStatisticsResponse get(long matchId, int setNumber) {
        var set = sets.findByMatchIdAndSetNumber(matchId, setNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nie znaleziono seta " + setNumber + " w meczu " + matchId));

        var teamLines = teams.findAllByMatchSetId(set.getId()).stream()
                .map(row -> TeamStatLine.of(
                        row.getTournamentTeamId(), row.getCounters(), row.getOpponentErrorPoints()))
                .sorted(Comparator.comparingLong(TeamStatLine::tournamentTeamId))
                .toList();

        return new SetStatisticsResponse(
                matchId,
                set.getSetNumber(),
                set.getTournamentTeam1Points(),
                set.getTournamentTeam2Points(),
                teamLines,
                getPlayerLines(set.getId())
        );
    }

    private List<PlayerStatLine> getPlayerLines(Long setId) {
        var rows = players.findAllByMatchSetId(setId);

        if (rows.isEmpty()) {
            return List.of();
        }

        var people = rosters.mapRosterPeopleByIds(
                rows.stream().map(PlayerSetStatistics::getTournamentRosterId).toList());

        // Kapitana znamy tylko z poziomu meczu, więc w statystykach seta pole jest puste.
        return rows.stream()
                .map(row -> PlayerStatLine.of(
                        people.get(row.getTournamentRosterId()),
                        row.getTournamentTeamId(), row.getCounters(), null))
                .sorted(PlayerStatLine.ORDER)
                .toList();
    }
}
