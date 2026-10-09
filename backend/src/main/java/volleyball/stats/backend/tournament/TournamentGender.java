package volleyball.stats.backend.tournament;

public enum TournamentGender {
    MEN(0),
    WOMEN(1),
    MEN_AND_WOMEN(2),
    MIXED(3);

    private final int visCode;

    TournamentGender(int visCode) {
        this.visCode = visCode;
    }

    public int getVisCode() {
        return visCode;
    }
}
