package volleyball.stats.backend.importer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration(proxyBeanMethods = false)
public class ImportExecutorConfig {
    
    @Bean(name = "importExecutor", destroyMethod = "shutdownNow")
    public ExecutorService importExecutor() {
        return Executors.newSingleThreadExecutor(Thread.ofPlatform().name("import").factory());
    }
}