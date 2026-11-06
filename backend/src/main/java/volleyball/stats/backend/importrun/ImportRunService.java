package volleyball.stats.backend.importrun;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImportRunService {
    private final ImportRunRepository repo;

    public ImportRun start(String season) {
        return repo.save(ImportRun.start(season));
    }

    public void success(ImportRun r, int c, int u, String n){
        r.success(c, u, n);
        repo.save(r);
    }

    public void fail(ImportRun r, String message){
        r.fail(message);
        repo.save(r);
    }

    public boolean isSeasonDone(String season) {
        return repo.existsBySeasonAndStatus(season, ImportStatus.SUCCESS);
    }

    /** Po awarii aplikacji zostają wpisy RUNNING – oznacz je jako nieudane. */
    @Transactional
    public void failStaleRuns() {
        repo.findByStatus(ImportStatus.RUNNING).forEach(r -> r.fail("Interrupted"));
    }
}
