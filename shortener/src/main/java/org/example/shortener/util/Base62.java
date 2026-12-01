package org.example.shortener.util;

public final class Base62 {
    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = 62;

    private Base62() {}

    public static String encode(long value) {
        if (value < 0) throw new IllegalArgumentException("value must be >= 0");
        if (value == 0) return String.valueOf(ALPHABET.charAt(0));

        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            sb.append(ALPHABET.charAt((int) (value % BASE)));
            value /= BASE;
        }
        return sb.reverse().toString();
    }

    public static String encode(long value, int minLength) {
        String s = encode(value);
        return "0".repeat(Math.max(0, minLength - s.length())) + s;
    }

    public static long decode(String text) {
        long result = 0;
        for (char c : text.toCharArray()) {
            int digit = ALPHABET.indexOf(c);
            if (digit < 0) throw new IllegalArgumentException("Invalid Base62 character: " + c);
            result = Math.addExact(Math.multiplyExact(result, BASE), digit);
        }
        return result;
    }
}
