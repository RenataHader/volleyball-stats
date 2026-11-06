package volleyball.stats.backend.tournamentroster;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TournamentRosterRepository
        extends JpaRepository<TournamentRoster, Long> {

    Optional<TournamentRoster> findByFivbId(Integer fivbId);

    Optional<TournamentRoster> findByTournamentTeamIdAndPlayerId(
            Long tournamentTeamId,
            Long playerId
    );
}