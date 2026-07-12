package com.ams.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Simple SHA-256 password hashing. This is a reasonable step up from
 * plaintext for a small internal school-lab tool. If you later expose
 * this system beyond the lab network, switch to bcrypt/argon2 (e.g. via
 * the jBCrypt library) which are designed to resist offline attacks.
 */
public final class PasswordUtil {

    private PasswordUtil() { }

    public static String hash(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public static boolean matches(String plainText, String hash) {
        return hash != null && hash.equals(hash(plainText));
    }
}
