package tracker.exception;

/**
 * Unit 2: Custom Exception Handling
 * Wraps JDBC / SQL errors into a clear application-level exception.
 */
public class DatabaseException extends Exception {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseException(String message) {
        super(message);
    }
}
