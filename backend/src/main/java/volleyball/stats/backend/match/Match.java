package volleyball.stats.backend.match;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name="match")
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long tournamentId;
    private Long tournamentTeam1Id;
    private Long tournamentTeam2Id;
    private OffsetDateTime  matchDate;
    private String city;
    private String venue;
    private Integer tournamentTeam1Sets;
    private Integer tournamentTeam2Sets;
    private String status;
    @Column(name = "fivb_id", nullable = false, unique = true)
    private Integer fivbId;


    public Match(Long tournamentId,
                 Long tournamentTeam1Id,
                 Long tournamentTeam2Id,
                 OffsetDateTime  matchDate,
                 String city,
                 String venue,
                 Integer tournamentTeam1Sets,
                 Integer tournamentTeam2Sets,
                 String status,
                 Integer fivbId){
        if (fivbId == null || fivbId <= 0) {
            throw new IllegalArgumentException("fivbId must be positive");
        }

        this.tournamentId = tournamentId;
        this.tournamentTeam1Id = tournamentTeam1Id;
        this.tournamentTeam2Id = tournamentTeam2Id;
        this.matchDate = matchDate;
        this.city = city;
        this.tournamentTeam1Sets = tournamentTeam1Sets;
        this.venue = venue;
        this.tournamentTeam2Sets = tournamentTeam2Sets;
        this.status = status;
        this.fivbId = fivbId;
    }

    protected Match(){}

    public Long getId() {
        return id;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public Long getTournamentTeam2Id() {
        return tournamentTeam2Id;
    }

    public Long getTournamentTeam1Id() {
        return tournamentTeam1Id;
    }

    public OffsetDateTime getMatchDate() {
        return matchDate;
    }

    public Integer getTournamentTeam1Sets() {
        return tournamentTeam1Sets;
    }

    public Integer getTournamentTeam2Sets() {
        return tournamentTeam2Sets;
    }

    public String getStatus() {
        return status;
    }

    public Integer getFivbId() {
        return fivbId;
    }

    public String getVenue() {
        return venue;
    }

    public String getCity() {
        return city;
    }
}
