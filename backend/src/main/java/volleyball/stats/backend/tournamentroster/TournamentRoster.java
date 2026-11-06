package volleyball.stats.backend.tournamentroster;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "tournament_roster")
public class TournamentRoster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long tournamentTeamId;
    private Long playerId;
    private Integer shirtNumber;
    private String position;
    private Integer height;
    private Boolean captain;
    @Column(name = "fivb_id", nullable = false, unique = true)
    private Integer fivbId;

    public TournamentRoster(Long tournamentTeamId,
                            Long playerId,
                            Integer shirtNumber,
                            String position,
                            Integer height,
                            Boolean captain,
                            Integer fivbId) {
        if (fivbId == null || fivbId <= 0) {
            throw new IllegalArgumentException("fivbId must be positive");
        }
        this.tournamentTeamId = tournamentTeamId;
        this.playerId = playerId;
        this.shirtNumber = shirtNumber;
        this.position = position;
        this.height = height;
        this.captain = captain;
        this.fivbId = fivbId;
    }

    protected TournamentRoster(){}

    public void updateShirtNumber(Integer shirtNumber) {
        if (shirtNumber != null) {
            this.shirtNumber = shirtNumber;
        }
    }
}
