package volleyball.stats.backend.tournamentroster;

public enum PlayerPosition {
    SETTER("1"),
    OUTSIDE_HITTER("2"),
    MIDDLE_BLOCKER("3"),
    LIBERO("4"),
    OPPOSITE("6"),
    UNKNOWN(null);

    private final String visCode;

    PlayerPosition(String visCode) {
        this.visCode = visCode;
    }

    public String visCode() {
        return visCode;
    }

    public static PlayerPosition fromVisCode(String code) {
        if (code == null) {
            return UNKNOWN;
        }

        return switch (code) {
            case "1" -> SETTER;
            case "2" -> OUTSIDE_HITTER;
            case "3" -> MIDDLE_BLOCKER;
            case "4" -> LIBERO;
            case "6" -> OPPOSITE;
            default -> UNKNOWN;
        };
    }
}