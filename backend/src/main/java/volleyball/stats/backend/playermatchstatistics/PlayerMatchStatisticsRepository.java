package volleyball.stats.backend.playermatchstatistics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerMatchStatisticsRepository
        extends JpaRepository<PlayerMatchStatistics, Long> {

    Optional<PlayerMatchStatistics> findByMatchIdAndTournamentRosterId(
            Long matchId,
            Long tournamentRosterId
    );

    List<PlayerMatchStatistics> findAllByMatchId(Long matchId);
}