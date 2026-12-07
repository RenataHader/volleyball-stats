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
@Table(name = "player_set_statistics")
public class PlayerSetStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long matchSetId;
    private Long tournamentTeamId;
    private Long tournamentRosterId;

    @Embedded
    private StatCounters counters;

    protected PlayerSetStatistics() {}

    public PlayerSetStatistics(
            Long matchSetId,
            Long tournamentTeamId,
            Long tournamentRosterId,
            StatCounters counters
    ) {
        this.matchSetId = matchSetId;
        this.tournamentTeamId = tournamentTeamId;
        this.tournamentRosterId = tournamentRosterId;
        this.counters = counters;
    }

    public void update(StatCounters counters) {
        this.counters = counters;
    }
}