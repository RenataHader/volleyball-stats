package volleyball.stats.backend.importrun;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportRunRepository extends JpaRepository<ImportRun, Long> {
    boolean existsBySeasonAndStatus(String season, ImportStatus status);
    List<ImportRun> findByStatus(ImportStatus status);
}