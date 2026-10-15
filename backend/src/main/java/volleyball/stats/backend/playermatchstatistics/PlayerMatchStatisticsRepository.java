package volleyball.stats.backend.playermatchstatistics;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerMatchStatisticsRepository extends JpaRepository<PlayerMatchStatistics, Long> {
}
