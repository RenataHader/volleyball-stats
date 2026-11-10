package volleyball.stats.backend.match;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Entity
@Table(name="match")
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    public static final String STATUS_FINISHED = "FINISHED";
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

    public void updateResult(
            OffsetDateTime matchDate,
            String city,
            String venue,
            Integer setsA,
            Integer setsB,
            String status
    ) {
        if (setsA != null && setsA < 0
                || setsB != null && setsB < 0) {
            throw new IllegalArgumentException(
                    "Number of sets must not be negative"
            );
        }

        if (matchDate != null) {
            this.matchDate = matchDate;
        }

        if (city != null && !city.isBlank()) {
            this.city = city.strip();
        }

        if (venue != null && !venue.isBlank()) {
            this.venue = venue.strip();
        }

        if (setsA != null) {
            this.tournamentTeam1Sets = setsA;
        }

        if (setsB != null) {
            this.tournamentTeam2Sets = setsB;
        }

        if (status != null && !status.isBlank()) {
            this.status = status.strip();
        }
    }
}
