package volleyball.stats.backend.playermatchstatistics;

public record PlayerMatchStatisticsResponse(Long id,
                                            Long matchId,
                                            Long tournamentTeamId,
                                            Long tournamentRosterId,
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
                                            Integer digErrors) {
}
