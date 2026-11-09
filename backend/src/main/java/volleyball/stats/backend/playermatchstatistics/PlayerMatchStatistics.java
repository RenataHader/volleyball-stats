package volleyball.stats.backend.playermatchstatistics;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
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
    private Boolean captain;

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
            Integer digErrors,
            Boolean captain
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
        this.captain = captain;
    }

    protected PlayerMatchStatistics() {}

    public void updateValues(PlayerMatchStatistics source) {
        if (source == null) {
            throw new IllegalArgumentException(
                    "Statistics source must not be null"
            );
        }

        if (!java.util.Objects.equals(matchId, source.matchId)
                || !java.util.Objects.equals(
                tournamentTeamId, source.tournamentTeamId)
                || !java.util.Objects.equals(
                tournamentRosterId, source.tournamentRosterId)) {
            throw new IllegalArgumentException("Cannot change the owner of player statistics");
        }

        this.captain = source.captain;

        if (source.points != null) {
            this.points = source.points;
        }
        if (source.attackAttempts != null) {
            this.attackAttempts = source.attackAttempts;
        }
        if (source.attackPoints != null) {
            this.attackPoints = source.attackPoints;
        }
        if (source.attackErrors != null) {
            this.attackErrors = source.attackErrors;
        }
        if (source.blockAttempts != null) {
            this.blockAttempts = source.blockAttempts;
        }
        if (source.blockPoints != null) {
            this.blockPoints = source.blockPoints;
        }
        if (source.blockErrors != null) {
            this.blockErrors = source.blockErrors;
        }
        if (source.serveAttempts != null) {
            this.serveAttempts = source.serveAttempts;
        }
        if (source.aces != null) {
            this.aces = source.aces;
        }
        if (source.serveErrors != null) {
            this.serveErrors = source.serveErrors;
        }
        if (source.receptionAttempts != null) {
            this.receptionAttempts = source.receptionAttempts;
        }
        if (source.receptionExcellent != null) {
            this.receptionExcellent = source.receptionExcellent;
        }
        if (source.receptionErrors != null) {
            this.receptionErrors = source.receptionErrors;
        }
        if (source.digAttempts != null) {
            this.digAttempts = source.digAttempts;
        }
        if (source.digExcellent != null) {
            this.digExcellent = source.digExcellent;
        }
        if (source.digErrors != null) {
            this.digErrors = source.digErrors;
        }
    }
}
