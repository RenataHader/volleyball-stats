package volleyball.stats.backend.set;

import jakarta.persistence.*;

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

    public Long getId() {
        return id;
    }

    public Long getMatchId() {
        return matchId;
    }

    public Integer getSetNumber() {
        return setNumber;
    }

    public Integer getTournamentTeam1Points() {
        return tournamentTeam1Points;
    }

    public Integer getTournamentTeam2Points() {
        return tournamentTeam2Points;
    }
}
