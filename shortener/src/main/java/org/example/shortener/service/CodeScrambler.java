package org.example.shortener.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

/**
 * Turns sequential IDs into unguessable ones. It is a keyed one-to-one mapping over
 * the range 0 .. 62^7 - 1, so different IDs always give different results.
 */
@Component
public class CodeScrambler {

    private static final long DOMAIN = 3_521_614_606_208L;   // 62^7 = number of possible 7-character codes
    private static final int HALF_BITS = 21;                 // 2 x 21 = 42 bits, and 2^42 is larger than 62^7
    private static final long HALF_MASK = (1L << HALF_BITS) - 1;
    private static final int ROUNDS = 6;

    private final SecretKeySpec key;

    public CodeScrambler(@Value("${app.code-secret}") String secret) {
        if (secret == null || secret.length() < 16)
            throw new IllegalStateException("app.code-secret must be at least 16 characters");
        this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    public long scramble(long id) {
        if (id < 0 || id >= DOMAIN) throw new IllegalArgumentException("id out of range: " + id);
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            long x = id;
            do {
                x = feistel(mac, x);
            } while (x >= DOMAIN);          // "cycle walking": keeps the result inside the 62^7 range
            return x;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private long feistel(Mac mac, long x) {
        long left = x >>> HALF_BITS;
        long right = x & HALF_MASK;
        for (int round = 0; round < ROUNDS; round++) {
            long next = left ^ roundFunction(mac, round, right);
            left = right;
            right = next;
        }
        return (left << HALF_BITS) | right;
    }

    private long roundFunction(Mac mac, int round, long half) {
        mac.update((byte) round);
        mac.update(ByteBuffer.allocate(8).putLong(half).array());
        byte[] h = mac.doFinal();           // doFinal also resets the Mac for the next call
        long v = ((h[0] & 0xFFL) << 16) | ((h[1] & 0xFFL) << 8) | (h[2] & 0xFFL);
        return v & HALF_MASK;
    }
}
