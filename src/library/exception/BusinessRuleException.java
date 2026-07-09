package library.exception;

/**
 * Thrown when an action violates a business rule, e.g. trying to borrow
 * a book that has no available copies, or returning a book twice.
 */
public class BusinessRuleException extends LibraryException {
    public BusinessRuleException(String message) { super(message); }
}
