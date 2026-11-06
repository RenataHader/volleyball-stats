package volleyball.stats.backend.teammatchstatistics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamMatchStatisticsRepository
        extends JpaRepository<TeamMatchStatistics, Long> {

    Optional<TeamMatchStatistics> findByMatchIdAndTournamentTeamId(
            Long matchId,
            Long tournamentTeamId
    );

    List<TeamMatchStatistics> findAllByMatchId(Long matchId);
}