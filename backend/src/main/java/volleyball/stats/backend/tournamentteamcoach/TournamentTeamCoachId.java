package volleyball.stats.backend.tournamentteamcoach;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class TournamentTeamCoachId {

    @Column(name = "tournament_team_id")
    private Long tournamentTeamId;

    @Column(name = "coach_id")
    private Long coachId;

    protected TournamentTeamCoachId() {}

    public TournamentTeamCoachId(Long tournamentTeamId, Long coachId) {
        this.tournamentTeamId = tournamentTeamId;
        this.coachId = coachId;
    }

    public Long getTournamentTeamId() { return tournamentTeamId; }
    public Long getCoachId() { return coachId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TournamentTeamCoachId that = (TournamentTeamCoachId) o;
        return Objects.equals(tournamentTeamId, that.tournamentTeamId)
                && Objects.equals(coachId, that.coachId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tournamentTeamId, coachId);
    }
}
