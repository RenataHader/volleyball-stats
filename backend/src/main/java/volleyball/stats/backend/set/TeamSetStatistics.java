package volleyball.stats.backend.set;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import volleyball.stats.backend.statistics.StatCounters;

@Getter
@Entity
@Table(name = "team_set_statistics")
public class TeamSetStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long matchSetId;
    private Long tournamentTeamId;

    @Embedded
    private StatCounters counters;

    private Integer opponentErrorPoints;

    protected TeamSetStatistics() {}

    public TeamSetStatistics(
            Long matchSetId,
            Long tournamentTeamId,
            StatCounters counters,
            Integer opponentErrorPoints
    ) {
        this.matchSetId = matchSetId;
        this.tournamentTeamId = tournamentTeamId;
        update(counters, opponentErrorPoints);
    }

    public void update(StatCounters counters, Integer opponentErrorPoints) {
        this.counters = counters;
        this.opponentErrorPoints = opponentErrorPoints;
    }
}