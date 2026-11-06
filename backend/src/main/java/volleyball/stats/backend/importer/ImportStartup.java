package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.import.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ImportStartup {

    private final ImportService importService;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        importService.start();
    }
}