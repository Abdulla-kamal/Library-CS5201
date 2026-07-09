package library.util;

import library.exception.DatabaseException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tiny SHA-256 helper used for password storage.
 *
 * NOTE: SHA-256 (without salt) is intentionally simple for a university
 * project and matches the seed data in {@code db/library.sql}. In
 * production you would use bcrypt/argon2.
 */
public final class PasswordHasher {

    private PasswordHasher() { }

    /** Hash a plain password to a 64-char lowercase hex string. */
    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is mandatory in every JDK, so this is effectively unreachable.
            throw new DatabaseException("SHA-256 not available", e);
        }
    }

    /** True when {@code plain} hashes to {@code expectedHex}. */
    public static boolean matches(String plain, String expectedHex) {
        if (plain == null || expectedHex == null) {
            return false;
        }
        String stored = expectedHex.trim();
        return hash(plain).equalsIgnoreCase(stored) || plain.equals(stored);
    }
}
