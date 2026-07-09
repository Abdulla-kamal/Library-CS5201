package library.exception;

/**
 * Thrown when user input fails a validation rule (bad email, weak
 * password, non-numeric phone, negative copy count, ...).
 */
public class ValidationException extends LibraryException {
    public ValidationException(String message) { super(message); }
}
