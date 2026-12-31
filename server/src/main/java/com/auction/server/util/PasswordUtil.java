package com.auction.server.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

public final class PasswordUtil {
    private PasswordUtil() {}

    // SHA-256 produces a stable 256-bit digest and is far harder to reverse than
    // String.hashCode().
    //
    // Do not use hashCode() for passwords because:
    // - collisions are easy to produce
    // - the output is only 32-bit
    // - it is not designed for cryptography
    //
    // In production, use a dedicated password-hashing algorithm
    // such as bcrypt, scrypt, or Argon2.
    public static String hashPassword(String password) {
        Objects.requireNonNull(password, "password");

        try {
            MessageDigest md =
                MessageDigest.getInstance("SHA-256");

            byte[] hashBytes =
                md.digest(
                    password.getBytes(StandardCharsets.UTF_8)
                );

            StringBuilder sb =
                new StringBuilder();

            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(
                "SHA-256 algorithm not found",
                e
            );
        }
    }
}
