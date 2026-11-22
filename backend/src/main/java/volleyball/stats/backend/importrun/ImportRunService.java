package volleyball.stats.backend.importrun;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ImportRunService {

    private final ImportRunRepository repo;

    public ImportRun start(Long tournamentId) {
        return repo.save(ImportRun.start(tournamentId));
    }

    public void success(ImportRun run, int created, int updated) {
        run.success(created, updated);
        repo.save(run);
    }

    public void fail(ImportRun run, int created, int updated, int failed, String message) {
        run.fail(created, updated, failed, message);
        repo.save(run);
    }

    public Optional<ImportRun> latest(Long tournamentId) {
        return repo.findFirstByTournamentIdOrderByIdDesc(tournamentId);
    }

    public boolean startedAfter(OffsetDateTime time) {
        return repo.existsByStartTimeAfter(time);
    }

    public long failedRunsAfter(Long tournamentId, OffsetDateTime after) {
        return repo.countByTournamentIdAndStatusAndStartTimeAfter(
                tournamentId, ImportStatus.FAILED, after);
    }

    @Transactional
    public void failStaleRuns() {
        repo.findByStatus(ImportStatus.RUNNING).forEach(run ->
                run.fail(run.getRecordsCreated(),
                        run.getRecordsUpdated(),
                        run.getRecordsFailed(),
                        "Interrupted"));
    }
}