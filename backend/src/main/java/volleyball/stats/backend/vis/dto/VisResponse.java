package volleyball.stats.backend.vis.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisResponse<T>(
        T data,
        Integer nbItems,
        Integer totalNbItems,
        Long version,
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<VisError> errors,
        VisError error) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VisError(String code, String message) {}
}
