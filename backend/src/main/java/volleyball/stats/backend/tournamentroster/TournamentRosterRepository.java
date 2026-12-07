package volleyball.stats.backend.tournamentroster;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import volleyball.stats.backend.tournamentteam.TeamRef;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface TournamentRosterRepository extends JpaRepository<TournamentRoster, Long> {

    List<TournamentRoster> findAllByFivbIdIn(Collection<Integer> fivbIds);

    List<TournamentRoster> findAllByTournamentTeamId(Long tournamentTeamId);

    @Query("""
        select new volleyball.stats.backend.tournamentroster.RosterPerson(
            roster.id, player.id, player.name, player.surname,
            roster.shirtNumber, roster.position)
        from TournamentRoster roster
        join Player player on player.id = roster.playerId
        where roster.id in :ids
        """)
    List<RosterPerson> findRosterPeopleByIds(@Param("ids") Collection<Long> ids);

    /** To samo co {@link #findRosterPeopleByIds}, ale jako mapa po id wpisu w kadrze. */
    default Map<Long, RosterPerson> mapRosterPeopleByIds(Collection<Long> ids) {
        return findRosterPeopleByIds(ids).stream()
                .collect(Collectors.toMap(RosterPerson::tournamentRosterId, Function.identity()));
    }
}
