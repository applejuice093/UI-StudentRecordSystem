package studentmanagementsystem;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Salted PBKDF2 password hashing so that login passwords are never stored
 * in plain text.
 *
 * Stored format: {@code pbkdf2$<iterations>$<base64 salt>$<base64 hash>}
 * which fits comfortably in the {@code users.password VARCHAR(255)} column.
 */
public final class PasswordHasher {

    static final String PREFIX = "pbkdf2";
    static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    static final int ITERATIONS = 210_000;
    static final int SALT_BYTES = 16;
    static final int KEY_BITS = 256;

    // Refuse corrupted stored values that would freeze the login screen.
    static final int MAX_VERIFY_ITERATIONS = 2_000_000;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    /** Hashes a password with a fresh random salt. */
    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("password must not be null");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        char[] chars = password.toCharArray();
        byte[] key;
        try {
            key = derive(chars, salt, ITERATIONS);
        } finally {
            java.util.Arrays.fill(chars, '\0');
        }
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIX + "$" + ITERATIONS + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(key);
    }

    /**
     * Checks a password against a value produced by {@link #hash(String)}.
     * Returns false (never throws) for null or malformed stored values.
     */
    public static boolean verify(String password, String stored) {
        if (password == null || !isHashed(stored)) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations <= 0 || iterations > MAX_VERIFY_ITERATIONS) {
                return false;
            }
            Base64.Decoder b64 = Base64.getDecoder();
            byte[] salt = b64.decode(parts[2]);
            byte[] expected = b64.decode(parts[3]);
            if (salt.length == 0 || expected.length == 0) {
                return false;
            }
            char[] chars = password.toCharArray();
            byte[] actual;
            try {
                actual = derive(chars, salt, iterations, expected.length * 8);
            } finally {
                java.util.Arrays.fill(chars, '\0');
            }
            // Constant-time comparison to avoid timing leaks.
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /** True if the stored value looks like one of our hashes (vs. a legacy plain-text password). */
    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX + "$");
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        return derive(password, salt, iterations, KEY_BITS);
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations, int keyBits) {
        if (keyBits <= 0) {
            throw new IllegalArgumentException("invalid key length");
        }
        try {
            KeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
            try {
                return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            } finally {
                if (spec instanceof PBEKeySpec) {
                    ((PBEKeySpec) spec).clearPassword();
                }
            }
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PBKDF2 is not available on this JVM", ex);
        }
    }
}
