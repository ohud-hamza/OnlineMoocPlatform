package com.mooc.onlinemooc.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Produces the opaque secrets that leave the API (bearer, reset and
 * verification tokens) and the SHA-256 digest that is stored instead. A leaked
 * table therefore holds no value that can be replayed as a working credential.
 */
public final class TokenHasher {

    // 256 bits, url safe so the value can sit inside a link
    private static final int TOKEN_BYTES = 32;

    private static final SecureRandom RANDOM = new SecureRandom();

    private TokenHasher() {
    }

    public static String generate() {
        byte[] bytes = new byte[TOKEN_BYTES];

        RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // 64 hex characters, which fits the 100 character tokenHash columns
    public static String hash(String rawToken) {

        if (rawToken == null) {
            throw new IllegalArgumentException(
                    "A token must be present to be hashed");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(
                            rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is not available",
                    exception);
        }
    }
}
