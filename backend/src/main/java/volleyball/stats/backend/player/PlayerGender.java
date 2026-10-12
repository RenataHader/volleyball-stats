package volleyball.stats.backend.player;

public enum PlayerGender {
    MEN(0),
    WOMEN(1);

    private final int visCode;

    PlayerGender(int visCode) {
        this.visCode = visCode;
    }

    public int getVisCode() {
        return visCode;
    }
}
