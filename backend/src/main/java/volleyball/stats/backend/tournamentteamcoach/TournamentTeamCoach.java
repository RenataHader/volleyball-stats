package volleyball.stats.backend.tournamentteamcoach;

import jakarta.persistence.*;

@Entity
@Table(name = "tournament_team_coach")
public class TournamentTeamCoach {

    @EmbeddedId
    private TournamentTeamCoachId id;

    protected TournamentTeamCoach() {}

    public TournamentTeamCoach(Long tournamentTeamId, Long coachId) {
        this.id = new TournamentTeamCoachId(tournamentTeamId, coachId);
    }

    public TournamentTeamCoachId getId() {
        return id;
    }

    public Long getTournamentTeamId() {
        return id.getTournamentTeamId();
    }

    public Long getCoachId() {
        return id.getCoachId();
    }
}
