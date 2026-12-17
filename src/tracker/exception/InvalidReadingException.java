package tracker.exception;

/**
 * Unit 2: Custom Exception Handling
 * Thrown when meter readings are negative, current reading is less than previous reading,
 * or date/month input is invalid.
 */
public class InvalidReadingException extends Exception {

    public InvalidReadingException(String message) {
        super(message);
    }
}
