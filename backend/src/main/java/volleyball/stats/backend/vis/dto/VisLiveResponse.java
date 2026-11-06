package volleyball.stats.backend.vis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisLiveResponse(
        List<ResponseItem> responses
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResponseItem(
            VisLiveDto volleyLive
    ) {}
}