package library.util;

import library.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Input validation using regular expressions (the "Regex" requirement).
 *
 * Every validator returns true/false for programmatic use AND throws a
 * {@link ValidationException} via the {@code require...} helpers so the
 * UI layer can rely on a single try/catch around form submission.
 */
public final class Validator {

    private Validator() { }   // utility class

    // ---- Compiled patterns (compiled once, reused many times) ---------------

    /**
     * Email: local-part@domain.tld
     *  - local-part: letters, digits, dots, underscores, percent, plus, minus
     *  - domain:     letters, digits, dots, hyphens
     *  - TLD:        2+ letters
     */
    public static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

    /**
     * Libyan mobile phone number.
     * Accepted examples:
     * - 0912345678
     * - 091 234 5678
     * - +218 91 234 5678
     *
     * Mobile prefixes used here: 91, 92, 93, 94, 95.
     */
    public static final Pattern PHONE =
            Pattern.compile("^(?:0(?:91|92|93|94|95)|\\+218[ -]?(?:91|92|93|94|95))[ -]?\\d{3}[ -]?\\d{4}$");

    /**
     * ISBN: optional "978-" prefixes then 10 or 13 digits with hyphens.
     * Accepts both ISBN-10 and ISBN-13 formats.
     */
    public static final Pattern ISBN =
            Pattern.compile("^(?:978[- ]?)?[0-9]{1,5}[- ]?[0-9]{1,7}[- ]?[0-9]{1,7}[- ]?[0-9X]$");

    /**
     * Password: at least 6 chars, must contain letters and digits.
     * This keeps the student demo usable while still showing regex validation.
     */
    public static final Pattern PASSWORD =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");

    /**
     * Username: 3-20 word characters (letters, digits, underscore).
     */
    public static final Pattern USERNAME =
            Pattern.compile("^\\w{3,20}$");

    // ---- boolean checks -----------------------------------------------------

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone).matches();
    }

    public static boolean isValidIsbn(String isbn) {
        return isbn != null && ISBN.matcher(isbn).matches();
    }

    public static boolean isValidPassword(String pw) {
        return pw != null && PASSWORD.matcher(pw).matches();
    }

    public static boolean isValidUsername(String u) {
        return u != null && USERNAME.matcher(u).matches();
    }

    // ---- throwing variants (used by forms) ---------------------------------

    public static void requireEmail(String email) {
        if (!isValidEmail(email))
            throw new ValidationException("Invalid email format: " + email);
    }

    public static void requirePhone(String phone) {
        if (!isValidPhone(phone))
            throw new ValidationException(
                    "Invalid Libyan mobile number. Use 0912345678 or +218 91 234 5678.");
    }

    public static void requireIsbn(String isbn) {
        if (!isValidIsbn(isbn))
            throw new ValidationException("Invalid ISBN format: " + isbn);
    }

    public static void requirePassword(String pw) {
        if (!isValidPassword(pw))
            throw new ValidationException(
                    "Password must be at least 6 characters and contain letters and digits.");
    }

    public static void requireUsername(String u) {
        if (!isValidUsername(u))
            throw new ValidationException(
                    "Username must be 3-20 word characters (letters, digits, _).");
    }

    /** requireNonBlank: utility used by every form. */
    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank())
            throw new ValidationException(fieldName + " must not be empty.");
    }

    /** requirePositive: utility used by copy-count / id fields. */
    public static void requirePositive(int value, String fieldName) {
        if (value <= 0)
            throw new ValidationException(fieldName + " must be a positive number.");
    }

    /** requireNonNegative: utility used by available-copy fields. */
    public static void requireNonNegative(int value, String fieldName) {
        if (value < 0)
            throw new ValidationException(fieldName + " must not be negative.");
    }

    /** requireAtMost: utility used for related numeric fields. */
    public static void requireAtMost(int value, int max, String fieldName, String maxFieldName) {
        if (value > max)
            throw new ValidationException(fieldName + " must not be greater than " + maxFieldName + ".");
    }
}
