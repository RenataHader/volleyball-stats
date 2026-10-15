package volleyball.stats.backend.playermatchstatistics;

import jakarta.persistence.*;

@Entity
@Table(name = "player_match_statistics")
public class PlayerMatchStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long matchId;
    private Long tournamentTeamId;
    private Long tournamentRosterId;
    private Integer points;
    private Integer attackAttempts;
    private Integer attackPoints;
    private Integer attackErrors;
    private Integer blockAttempts;
    private Integer blockPoints;
    private Integer blockErrors;
    private Integer serveAttempts;
    private Integer aces;
    private Integer serveErrors;
    private Integer receptionAttempts;
    private Integer receptionExcellent;
    private Integer receptionErrors;
    private Integer digAttempts;
    private Integer digExcellent;
    private Integer digErrors;

    public PlayerMatchStatistics(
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
            Integer digErrors
    ) {
        if (matchId == null || matchId <= 0) {
            throw new IllegalArgumentException("matchId must be positive");
        }
        if (tournamentTeamId == null || tournamentTeamId <= 0) {
            throw new IllegalArgumentException("tournamentTeamId must be positive");
        }
        if (tournamentRosterId == null || tournamentRosterId <= 0) {
            throw new IllegalArgumentException("tournamentRosterId must be positive");
        }

        this.matchId = matchId;
        this.tournamentTeamId = tournamentTeamId;
        this.tournamentRosterId = tournamentRosterId;
        this.points = points;
        this.attackAttempts = attackAttempts;
        this.attackPoints = attackPoints;
        this.attackErrors = attackErrors;
        this.blockAttempts = blockAttempts;
        this.blockPoints = blockPoints;
        this.blockErrors = blockErrors;
        this.serveAttempts = serveAttempts;
        this.aces = aces;
        this.serveErrors = serveErrors;
        this.receptionAttempts = receptionAttempts;
        this.receptionExcellent = receptionExcellent;
        this.receptionErrors = receptionErrors;
        this.digAttempts = digAttempts;
        this.digExcellent = digExcellent;
        this.digErrors = digErrors;
    }

    protected PlayerMatchStatistics() {}

    public Long getId() {
        return id;
    }

    public Long getMatchId() {
        return matchId;
    }

    public Long getTournamentTeamId() {
        return tournamentTeamId;
    }

    public Long getTournamentRosterId() {
        return tournamentRosterId;
    }

    public Integer getPoints() {
        return points;
    }

    public Integer getAttackAttempts() {
        return attackAttempts;
    }

    public Integer getAttackPoints() {
        return attackPoints;
    }

    public Integer getAttackErrors() {
        return attackErrors;
    }

    public Integer getBlockAttempts() {
        return blockAttempts;
    }

    public Integer getBlockPoints() {
        return blockPoints;
    }

    public Integer getBlockErrors() {
        return blockErrors;
    }

    public Integer getServeAttempts() {
        return serveAttempts;
    }

    public Integer getAces() {
        return aces;
    }

    public Integer getServeErrors() {
        return serveErrors;
    }

    public Integer getReceptionAttempts() {
        return receptionAttempts;
    }

    public Integer getReceptionExcellent() {
        return receptionExcellent;
    }

    public Integer getReceptionErrors() {
        return receptionErrors;
    }

    public Integer getDigAttempts() {
        return digAttempts;
    }

    public Integer getDigExcellent() {
        return digExcellent;
    }

    public Integer getDigErrors() {
        return digErrors;
    }
}
