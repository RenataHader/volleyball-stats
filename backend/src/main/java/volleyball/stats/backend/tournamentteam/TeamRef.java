package volleyball.stats.backend.tournamentteam;

public record TeamRef(
        Long tournamentTeamId,
        Long teamId,
        String name,
        String countryCode
) {}