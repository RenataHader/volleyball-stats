package volleyball.stats.backend.tournament;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "tournament")
public class Tournament {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String season;
    @Enumerated(EnumType.STRING)
    private TournamentGender gender;
    private LocalDate startDate;
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    private TournamentStatus status;
    @Column(name = "fivb_id", nullable = false, unique = true)
    private Integer fivbId;

    public Tournament(String name,
               String season,
               TournamentGender gender,
               LocalDate startDate,
               LocalDate endDate,
               TournamentStatus status,
               Integer fivbId){
        if (fivbId == null || fivbId <= 0) {
            throw new IllegalArgumentException(
                    "fivbId must be positive"
            );
        }

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "endDate cannot be before startDate"
            );
        }
        this.name = name;
        this.season = season;
        this.gender = gender;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.fivbId = fivbId;
    }

    protected Tournament() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getFivbId() {
        return fivbId;
    }

    public TournamentStatus getStatus() {
        return status;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public TournamentGender getGender() {
        return gender;
    }

    public String getSeason() {
        return season;
    }
}
