package volleyball.stats.backend.vis;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.net.URI;
import java.time.Duration;

@ConfigurationProperties(prefix = "vis")
public record VisProperties(URI endpoint,
                            @DefaultValue("5s") Duration connectTimeout,
                            @DefaultValue("30s") Duration readTimeout,
                            @DefaultValue("") String appId,
                            @DefaultValue("51336") int liveOptions) {
    public VisProperties {
        if (endpoint == null
                || !"https".equalsIgnoreCase(endpoint.getScheme())
                || endpoint.getHost() == null) {
            throw new IllegalArgumentException("vis.endpoint must be a valid HTTPS URL");
        }
        validateTimeout(connectTimeout, "vis.connect-timeout");
        validateTimeout(readTimeout, "vis.read-timeout");

        appId = appId == null ? "" : appId.strip();

        if (liveOptions <= 0)
            throw new IllegalArgumentException("vis.live-options must be positive");
    }

    private static void validateTimeout(Duration timeout, String property) {
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException(property + " must be positive");
        }
    }
}
