package volleyball.stats.backend.tournament;

import volleyball.stats.backend.vis.VisApiException;

import java.util.Arrays;

public enum TournamentStatus {
    SCHEDULED(1),
    CONFIRMED(2),
    RUNNING(3),
    FINISHED(4),
    CANCELED(5);

    private final int visCode;

    TournamentStatus(int visCode) {
        this.visCode = visCode;
    }

    public static TournamentStatus fromVisCode(Integer code) {
        if (code == null) {
            return null;
        }

        return Arrays.stream(values())
                .filter(status -> status.visCode == code)
                .findFirst()
                .orElseThrow(() -> new VisApiException(
                        "Unknown FIVB tournament status: " + code
                ));
    }
}
