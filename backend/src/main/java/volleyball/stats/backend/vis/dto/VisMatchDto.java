package volleyball.stats.backend.vis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisMatchDto(
        Integer no,
        Integer noTournament,
        Integer status
) {}