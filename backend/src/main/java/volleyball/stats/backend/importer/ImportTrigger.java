package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import volleyball.stats.backend.importrun.ImportRunService;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class ImportTrigger {

    private final ImportService importService;
    private final ImportRunService runs;
    private final ImportProperties props;

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        runs.failStaleRuns();

        boolean recentlyImported = runs.startedAfter(OffsetDateTime.now().minus(props.startupInterval()));

        if (props.enabled() && !recentlyImported) {
            importService.start();
        }
    }

    @Scheduled(cron = "${app.import.cron:-}", zone = "${app.import.zone:Europe/Warsaw}")
    public void scheduled() {
        if (props.enabled()) {
            importService.start();
        }
    }
}