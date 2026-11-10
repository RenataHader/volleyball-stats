package volleyball.stats.backend.teammatchstatistics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamMatchStatisticsRepository extends JpaRepository<TeamMatchStatistics, Long> {

    List<TeamMatchStatistics> findAllByMatchId(Long matchId);
}