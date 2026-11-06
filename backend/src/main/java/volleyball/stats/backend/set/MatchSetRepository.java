package volleyball.stats.backend.set;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatchSetRepository extends JpaRepository<MatchSet, Long> {

    Optional<MatchSet> findByMatchIdAndSetNumber(
            Long matchId,
            Integer setNumber
    );

    List<MatchSet> findAllByMatchId(Long matchId);
}