package volleyball.stats.backend.importrun;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ImportRunRepository extends JpaRepository<ImportRun, Long> {

    List<ImportRun> findByStatus(ImportStatus status);

    Optional<ImportRun> findFirstByTournamentIdOrderByIdDesc(Long tournamentId);

    boolean existsByStartTimeAfter(OffsetDateTime time);

    long countByTournamentIdAndStatusAndStartTimeAfter(Long tournamentId, ImportStatus status, OffsetDateTime after);
}