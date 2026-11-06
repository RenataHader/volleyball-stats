package volleyball.stats.backend.vis;

public class VisApiException extends RuntimeException {

    public VisApiException(String message) {
        super(message);
    }

    public VisApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
