package volleyball.stats.backend.set;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerSetStatisticsRepository
        extends JpaRepository<PlayerSetStatistics, Long> {

    List<PlayerSetStatistics> findAllByMatchSetId(Long matchSetId);
}