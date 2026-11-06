package volleyball.stats.backend.player;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Entity
@Table(name = "player")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String surname;
    private LocalDate birthDate;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PlayerGender gender;
    @Column(length = 3)
    private String nationality;
    @Column(name = "fivb_id", nullable = false, unique = true)
    private Integer fivbId;

    public Player(String name,
                 String surname,
                 LocalDate birthDate,
                  PlayerGender gender,
                 String nationality,
                  Integer fivbId){
        if (fivbId == null || fivbId <= 0) {
            throw new IllegalArgumentException("fivbId must be positive");
        }
        this.name = name;
        this.surname = surname;
        this.birthDate = birthDate;
        this.gender = gender;
        this.nationality = nationality;
        this.fivbId = fivbId;
    }

    protected Player() {}

    public void updatePersonalDetails(
            String name,
            String surname,
            LocalDate birthDate
    ) {
        if (name != null && !name.isBlank()) {
            this.name = name.strip();
        }

        if (surname != null && !surname.isBlank()) {
            this.surname = surname.strip();
        }

        if (birthDate != null) {
            this.birthDate = birthDate;
        }
    }
}
