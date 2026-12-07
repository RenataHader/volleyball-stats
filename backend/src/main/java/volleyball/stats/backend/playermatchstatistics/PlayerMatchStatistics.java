package volleyball.stats.backend.playermatchstatistics;

import jakarta.persistence.*;
import lombok.Getter;
import volleyball.stats.backend.statistics.StatCounters;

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

    @Embedded
    private StatCounters counters;

    private Boolean captain;

    protected PlayerMatchStatistics() {}

    public PlayerMatchStatistics(
            Long matchId,
            Long tournamentTeamId,
            Long tournamentRosterId,
            StatCounters counters,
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
        update(counters, captain);
    }

    public void update(StatCounters counters, Boolean captain) {
        this.counters = counters;
        this.captain = captain;
    }

    /** Hibernate daje null, gdy wszystkie kolumny liczników są puste. */
    public StatCounters getCounters() {
        return counters != null ? counters : StatCounters.empty();
    }
}
