package volleyball.stats.backend.tournamentteamcoach;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TournamentTeamCoachRepository extends JpaRepository<TournamentTeamCoach, TournamentTeamCoachId> {

    List<TournamentTeamCoach> findByIdTournamentTeamId(Long tournamentTeamId);

    List<TournamentTeamCoach> findByIdCoachId(Long coachId);
}
