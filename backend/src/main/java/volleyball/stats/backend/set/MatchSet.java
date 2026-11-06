package volleyball.stats.backend.set;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name= "match_set")
public class MatchSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long matchId;
    private Integer setNumber;
    private Integer tournamentTeam1Points;
    private Integer tournamentTeam2Points;

    public MatchSet(Long matchId,
                    Integer setNumber,
                    Integer tournamentTeam1Points,
                    Integer tournamentTeam2Points) {
        this.matchId = matchId;
        this.setNumber = setNumber;
        this.tournamentTeam1Points = tournamentTeam1Points;
        this.tournamentTeam2Points = tournamentTeam2Points;
    }

    protected MatchSet(){}

    public void updatePoints(
            Integer pointsA,
            Integer pointsB
    ) {
        if (pointsA != null && pointsA < 0
                || pointsB != null && pointsB < 0) {
            throw new IllegalArgumentException(
                    "Set points must not be negative"
            );
        }

        if (pointsA != null) {
            this.tournamentTeam1Points = pointsA;
        }

        if (pointsB != null) {
            this.tournamentTeam2Points = pointsB;
        }
    }
}
