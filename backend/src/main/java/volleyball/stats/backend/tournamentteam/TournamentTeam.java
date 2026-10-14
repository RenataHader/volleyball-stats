package volleyball.stats.backend.tournamentteam;

import jakarta.persistence.*;

@Entity
@Table(name = "tournament_team")
public class TournamentTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long tournamentId;
    private Long teamId;
    @Column(name = "fivb_id", nullable = false, unique = true)
    private Integer fivbId;

    public TournamentTeam(Long tournamentId,
                          Long teamId,
                          Integer fivbId) {
        this.tournamentId = tournamentId;
        this.teamId = teamId;
        this.fivbId = fivbId;
    }

    protected TournamentTeam(){}

    public Long getId() {
        return id;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public Long getTeamId() {
        return teamId;
    }

    public Integer getFivbId() {
        return fivbId;
    }
}
