package volleyball.stats.backend.statistics;

public record DerivedStats(
        Double attackPercent,
        Double receptionPerfectPercent,
        Double digPercent,
        long ownErrors
) {}