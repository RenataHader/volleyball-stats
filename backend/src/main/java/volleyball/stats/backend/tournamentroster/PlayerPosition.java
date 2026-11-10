package volleyball.stats.backend.tournamentroster;

public enum PlayerPosition {
    SETTER,
    OUTSIDE_HITTER,
    MIDDLE_BLOCKER,
    LIBERO,
    OPPOSITE,
    UNKNOWN;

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