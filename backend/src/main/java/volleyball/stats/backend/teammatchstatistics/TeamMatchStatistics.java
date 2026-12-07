package volleyball.stats.backend.teammatchstatistics;

import jakarta.persistence.*;
import lombok.Getter;
import volleyball.stats.backend.statistics.StatCounters;

@Getter
@Entity
@Table(name = "team_match_statistics")
public class TeamMatchStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long matchId;
    private Long tournamentTeamId;

    @Embedded
    private StatCounters counters;

    private Integer opponentErrorPoints;

    protected TeamMatchStatistics() {}

    public TeamMatchStatistics(
            Long matchId,
            Long tournamentTeamId,
            StatCounters counters,
            Integer opponentErrorPoints
    ) {
        if (matchId == null || matchId <= 0) {
            throw new IllegalArgumentException("matchId must be positive");
        }
        if (tournamentTeamId == null || tournamentTeamId <= 0) {
            throw new IllegalArgumentException("tournamentTeamId must be positive");
        }
        this.matchId = matchId;
        this.tournamentTeamId = tournamentTeamId;
        update(counters, opponentErrorPoints);
    }

    public void update(StatCounters counters, Integer opponentErrorPoints) {
        this.counters = counters;
        this.opponentErrorPoints = opponentErrorPoints;
    }

    /** Hibernate daje null, gdy wszystkie kolumny liczników są puste. */
    public StatCounters getCounters() {
        return counters != null ? counters : StatCounters.empty();
    }
}
