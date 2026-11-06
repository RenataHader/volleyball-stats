package volleyball.stats.backend.tournamentteam;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TournamentTeamRepository
        extends JpaRepository<TournamentTeam, Long> {

    Optional<TournamentTeam> findByFivbId(Integer fivbId);
}