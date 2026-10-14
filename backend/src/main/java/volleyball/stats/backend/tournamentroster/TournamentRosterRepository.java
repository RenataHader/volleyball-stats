package volleyball.stats.backend.tournamentroster;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentRosterRepository extends JpaRepository<TournamentRoster, Long> {
}
