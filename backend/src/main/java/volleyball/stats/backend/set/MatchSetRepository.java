package volleyball.stats.backend.set;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import java.util.List;

public interface MatchSetRepository extends JpaRepository<MatchSet, Long> {

    List<MatchSet> findAllByMatchId(Long matchId);

    Optional<MatchSet> findByMatchIdAndSetNumber(Long matchId, Integer setNumber);
}