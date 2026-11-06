package volleyball.stats.backend.team;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name="team")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TeamGender gender;
    private String countryCode;
    private String confederation;

    public Team(String name,
                TeamGender gender,
                String countryCode,
                String confederation) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.name = name;
        this.gender = gender;
        this.countryCode = countryCode;
        this.confederation = confederation;
    }

    protected Team(){}

}
