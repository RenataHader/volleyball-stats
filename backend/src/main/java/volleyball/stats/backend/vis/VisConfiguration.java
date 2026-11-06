package volleyball.stats.backend.vis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class VisConfiguration {
    @Bean("visRestClient")
    public RestClient visRestClient(VisProperties properties, RestClient.Builder builder) {

        var factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(properties.connectTimeout());
        factory.setReadTimeout(properties.readTimeout());
        builder.baseUrl(properties.endpoint().toString())
                .requestFactory(factory)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE);

        // Public requests do not require user credentials. The app ID is separate.
        if (properties.appId() != null && !properties.appId().isBlank()) {
            builder.defaultHeader("X-FIVB-App-ID", properties.appId().strip());
        }
        return builder.build();
    }
}
