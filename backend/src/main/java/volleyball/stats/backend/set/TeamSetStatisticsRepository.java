package volleyball.stats.backend.set;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamSetStatisticsRepository
        extends JpaRepository<TeamSetStatistics, Long> {

    List<TeamSetStatistics> findAllByMatchSetId(Long matchSetId);
}