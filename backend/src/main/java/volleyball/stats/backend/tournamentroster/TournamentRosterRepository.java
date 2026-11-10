package volleyball.stats.backend.tournamentroster;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface TournamentRosterRepository extends JpaRepository<TournamentRoster, Long> {

    List<TournamentRoster> findAllByFivbIdIn(Collection<Integer> fivbIds);

    List<TournamentRoster> findAllByTournamentTeamId(Long tournamentTeamId);
}