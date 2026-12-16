package workshop.exercises.currency;

/** No exchange rate could be obtained for the requested pair. */
public class RateUnavailableException extends RuntimeException {

    public RateUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
