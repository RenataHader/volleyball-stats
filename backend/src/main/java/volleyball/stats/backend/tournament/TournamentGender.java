package volleyball.stats.backend.tournament;

import volleyball.stats.backend.player.PlayerGender;
import volleyball.stats.backend.team.TeamGender;
import volleyball.stats.backend.vis.VisApiException;

import java.util.Arrays;

public enum TournamentGender {
    MEN(0),
    WOMEN(1),
    MEN_AND_WOMEN(2),
    MIXED(3);

    private final int visCode;

    TournamentGender(int visCode) {
        this.visCode = visCode;
    }

    public static TournamentGender fromVisCode(Integer code) {
        if (code == null) return null;
        return Arrays.stream(values()).filter(g -> g.visCode == code).findFirst()
                .orElseThrow(() -> new VisApiException("Unknown FIVB tournament gender: " + code));
    }

    public PlayerGender toPlayerGender() {
        return switch (this) {
            case MEN -> PlayerGender.MEN;
            case WOMEN -> PlayerGender.WOMEN;
            default -> throw new VisApiException("Unsupported tournament gender: " + this);
        };
    }

    public TeamGender toTeamGender() {   // analogicznie
        return switch (this) {
            case MEN -> TeamGender.MEN;
            case WOMEN -> TeamGender.WOMEN;
            default -> throw new VisApiException("Unsupported tournament gender: " + this);
        };
    }
}
