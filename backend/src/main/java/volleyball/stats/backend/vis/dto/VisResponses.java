package volleyball.stats.backend.vis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisResponses<T>(
        List<VisResponse<T>> responses
) {}