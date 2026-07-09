package library.exception;

/**
 * Thrown when a lookup (book by id, member by id, ...) returns nothing.
 */
public class NotFoundException extends LibraryException {
    public NotFoundException(String message) { super(message); }
}
