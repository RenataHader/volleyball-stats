package volleyball.stats.backend.team;

public enum TeamGender {
    MEN(0),
    WOMEN(1),
    MEN_AND_WOMEN(2),
    MIXED(3);

    private final int visCode;

    TeamGender(int visCode) {
        this.visCode = visCode;
    }
    public int getVisCode() {
        return visCode;
    }
}

