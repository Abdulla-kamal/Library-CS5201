package library.exception;

/**
 * Thrown on failed login (unknown user or wrong password).
 */
public class AuthenticationException extends LibraryException {
    public AuthenticationException(String message) { super(message); }
}
