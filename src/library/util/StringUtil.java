package library.util;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Advanced String-handling helpers (the "Advanced String" requirement).
 *
 * Showcases:
 *   - StringBuilder          (title-case, join)
 *   - String.split           (CSV / name parsing)
 *   - String.substring       (masking phone numbers)
 *   - String.join            (comma-list building)
 *   - String.replaceAll      (with regex)
 */
public final class StringUtil {

    private StringUtil() { }

    /**
     * Convert "clean code" -> "Clean Code" using a StringBuilder.
     */
    public static String toTitleCase(String input) {
        if (input == null || input.isBlank()) return "";
        StringBuilder sb = new StringBuilder(input.length());
        for (String word : input.trim().split("\\s+")) {
            if (word.isEmpty()) continue;
            sb.append(Character.toUpperCase(word.charAt(0)))
              .append(word.substring(1).toLowerCase())
              .append(' ');
        }
        return sb.toString().stripTrailing();
    }

    /**
     * Mask the middle of a phone number: "+218 91 234 5678" -> "+218****5678".
     * Demonstrates substring + StringBuilder.
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return phone;
        String head = phone.substring(0, 4);
        String tail = phone.substring(phone.length() - 4);
        return head + "****" + tail;
    }

    /**
     * Parse a single CSV line "Clean Code,Robert Martin,3" into trimmed parts.
     * Demonstrates split + limit + Arrays.stream.
     */
    public static String[] splitCsv(String line) {
        if (line == null) return new String[0];
        return Arrays.stream(line.split(",", -1))
                     .map(String::trim)
                     .toArray(String[]::new);
    }

    /** Reverse-join a list of tokens with ", ". Demonstrates String.join. */
    public static String joinWithComma(String... parts) {
        return Arrays.stream(parts)
                     .filter(Objects::nonNull)
                     .filter(p -> !p.isBlank())
                     .collect(Collectors.joining(", "));
    }

    /** Generate initials: "Robert C. Martin" -> "RCM". */
    public static String initials(String name) {
        if (name == null || name.isBlank()) return "";
        return Arrays.stream(name.trim().split("\\s+"))
                     .filter(w -> !w.isEmpty())
                     .map(w -> String.valueOf(Character.toUpperCase(w.charAt(0))))
                     .collect(Collectors.joining());
    }

    /** Remove all non-digit characters: "+218 91-234-5678" -> "218912345678". */
    public static String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    /**
     * Convert accepted Libyan mobile forms to one display format:
     * "0912345678" or "+218912345678" -> "+218 91 234 5678".
     */
    public static String toLibyanMobileFormat(String phone) {
        String digits = digitsOnly(phone);
        String national;

        if (digits.startsWith("218") && digits.length() == 12) {
            national = digits.substring(3);
        } else if (digits.startsWith("0") && digits.length() == 10) {
            national = digits.substring(1);
        } else {
            return phone == null ? "" : phone.trim();
        }

        return "+218 %s %s %s".formatted(
                national.substring(0, 2),
                national.substring(2, 5),
                national.substring(5));
    }

    /** Truncate to maxLen characters and append "..." if truncated. */
    public static String truncate(String value, int maxLen) {
        if (value == null) return "";
        return value.length() <= maxLen
                ? value
                : value.substring(0, maxLen) + "...";
    }
}
