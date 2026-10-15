package volleyball.stats.backend.teammatchstatistics;

public record TeamMatchStatisticsResponse(Long id,
                                          Long matchId,
                                          Long tournamentTeamId,
                                          Integer points,
                                          Integer attackAttempts,
                                          Integer attackPoints,
                                          Integer attackErrors,
                                          Integer blockAttempts,
                                          Integer blockPoints,
                                          Integer blockErrors,
                                          Integer serveAttempts,
                                          Integer aces,
                                          Integer serveErrors,
                                          Integer receptionAttempts,
                                          Integer receptionExcellent,
                                          Integer receptionErrors,
                                          Integer digAttempts,
                                          Integer digExcellent,
                                          Integer digErrors,
                                          Integer opponentErrorPoints) {
}
