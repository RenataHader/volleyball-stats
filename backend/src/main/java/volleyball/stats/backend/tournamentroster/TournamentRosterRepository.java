package volleyball.stats.backend.tournamentroster;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import volleyball.stats.backend.tournamentteam.TeamRef;

import java.util.Collection;
import java.util.List;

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
}