package volleyball.stats.backend.vis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisLiveDto(
        Integer pollDelay,
        Long version,
        MatchDto match,
        TournamentDto tournament,
        List<TeamDto> teams,
        List<SetDto> sets
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MatchDto(
            Integer no,
            Integer status,
            Integer noTeamA,
            Integer noTeamB,
            OffsetDateTime beginDateTime,
            OffsetDateTime endDateTime,
            Integer matchPointsA,
            Integer matchPointsB,
            List<StatisticsDto> playerStatistics,
            List<StatisticsDto> teamStatistics,
            MatchDetailsDto volleyballMatch
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MatchDetailsDto(
            Integer no,
            String city,
            String countryCode,
            String hall,
            OffsetDateTime dateTimeUtc,
            Integer noDocumentP2
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TournamentDto(
            Integer no,
            String code,
            String name,
            TournamentDetailsDto volleyballTournament
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TournamentDetailsDto(
            Integer no,
            String name,
            String season,
            Integer gender,
            LocalDate startDate,
            LocalDate endDate
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TeamDto(
            Integer no,
            String code,
            String name,
            List<PlayerDto> players
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PlayerDto(
            Integer no,
            Integer noShirt,
            Boolean isCaptain,
            Boolean isLibero,
            PlayerDetailsDto volleyballPlayer
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PlayerDetailsDto(
            Integer no,
            Integer noPlayer,
            String firstNamePlayer,
            String lastNamePlayer,
            LocalDate birthdate,
            Integer height,
            Integer position,
            Boolean isCaptain,
            Boolean isLibero
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SetDto(
            Integer no,
            Integer duration,
            Integer pointsTeamA,
            Integer pointsTeamB,
            List<StatisticsDto> playerStatistics,
            List<StatisticsDto> teamStatistics
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StatisticsDto(
            Integer noPlayer,
            Integer noTeam,

            Integer totalPoints,
            Integer teamTotalPoints,
            Integer opponentErrors,

            Integer spikeTotalAttempts,
            Integer spikePoint,
            Integer spikeFault,

            Integer blockTotalAttempts,
            Integer blockPoint,
            Integer blockFault,

            Integer serveTotalAttempts,
            Integer servePoint,
            Integer serveFault,

            Integer receptionTotalAttempts,
            Integer receptionExcellent,
            Integer receptionFault,

            Integer digTotalAttempts,
            Integer digExcellent,
            Integer digFault
    ) {}
}