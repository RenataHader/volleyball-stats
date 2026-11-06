package volleyball.stats.backend.vis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisTournamentDto(Integer no,
                               String code,
                               String name,
                               String season,
                               Integer gender,
                               LocalDate startDate,
                               LocalDate endDate,
                               Integer status,
                               Integer teamType,
                               Boolean containsStatistics,
                               Boolean isVisManaged) {}
