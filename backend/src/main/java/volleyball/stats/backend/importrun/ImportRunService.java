package volleyball.stats.backend.importrun;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImportRunService {
    private final ImportRunRepository repo;

    public ImportRun start(Long tournamentId) {
        return repo.save(ImportRun.start(tournamentId));
    }

    public boolean isTournamentDone(Long tournamentId) {
        return repo.existsByTournamentIdAndStatus(tournamentId, ImportStatus.SUCCESS);
    }

    public void success(ImportRun r, int c, int u, String n){
        r.success(c, u, n);
        repo.save(r);
    }

    public void fail(ImportRun run, int created, int updated, int failed, String message) {
        run.fail(created, updated, failed, message);
        repo.save(run);
    }

    /** Po awarii aplikacji zostają wpisy RUNNING – oznacz je jako nieudane. */
    @Transactional
    public void failStaleRuns() {
        repo.findByStatus(ImportStatus.RUNNING).forEach(run ->
                run.fail(
                        run.getRecordsCreated(),
                        run.getRecordsUpdated(),
                        run.getRecordsFailed(),
                        "Interrupted"
                )
        );
    }
}
