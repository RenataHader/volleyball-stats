package volleyball.stats.backend.playermatchstatistics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerMatchStatisticsRepository extends JpaRepository<PlayerMatchStatistics, Long> {

    List<PlayerMatchStatistics> findAllByMatchId(Long matchId);
}