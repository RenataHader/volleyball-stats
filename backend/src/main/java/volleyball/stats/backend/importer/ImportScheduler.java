package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImportScheduler {

    private final ImportService importService;

    @Scheduled(cron = "${app.import.cron:-}", zone = "${app.import.zone:Europe/Warsaw}")
    public void refresh() {
        importService.start();
    }
}