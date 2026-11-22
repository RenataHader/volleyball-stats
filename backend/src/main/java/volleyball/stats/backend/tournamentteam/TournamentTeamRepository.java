package volleyball.stats.backend.tournamentteam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TournamentTeamRepository extends JpaRepository<TournamentTeam, Long> {

    Optional<TournamentTeam> findByFivbId(Integer fivbId);

    @Query("""

            select new volleyball.stats.backend.tournamentteam.TeamRef(
            tt.id, team.id, team.name, team.countryCode)
        from TournamentTeam tt
        join Team team on team.id = tt.teamId
        where tt.id in :ids
        """)
    List<TeamRef> findTeamRefsByIds(@Param("ids") Collection<Long> ids);
}