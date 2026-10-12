package volleyball.stats.backend.coach;

import jakarta.persistence.*;

@Entity
@Table(name = "coach")
public class Coach {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String surname;
    private String nationality;

    public Coach(String name,
                 String surname,
                 String nationality){
        this.name = name;
        this.surname = surname;
        this.nationality = nationality;
    }

    protected Coach() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getNationality() {
        return nationality;
    }
}
