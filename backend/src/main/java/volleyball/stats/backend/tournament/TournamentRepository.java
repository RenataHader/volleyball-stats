package volleyball.stats.backend.tournament;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    Optional<Tournament> findByFivbId(Integer fivbId);
}
