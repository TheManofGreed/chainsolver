package chain.domain;

public record Overlap(int length) {
    public Overlap {
        if (length < 1) throw new IllegalArgumentException("Overlap length must be >= 1");
    }

    /** Returns the smallest k (1..min(len(a), len(b))) where a[-k:] equals b[:k], or 0 if none exists. */
    public static int minOverlap(String a, String b) {
        if (a == null || b == null) throw new IllegalArgumentException("Strings must not be null");
        if (a.isEmpty() || b.isEmpty()) return 0;
        int max = Math.min(a.length(), b.length());
        for (int k = 1; k <= max; k++) {
            if (a.regionMatches(a.length() - k, b, 0, k)) return k;
        }
        return 0;
    }
}
