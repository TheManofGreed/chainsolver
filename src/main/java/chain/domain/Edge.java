package chain.domain;

public record Edge(int from, int to, Overlap overlap, int gain) {
    public Edge {
        if (from < 0 || to < 0) throw new IllegalArgumentException("Negative index");
        if (from == to) throw new IllegalArgumentException("Self-loop not allowed");
        if (overlap == null) throw new IllegalArgumentException("overlap is required");
        if (gain <= 0) throw new IllegalArgumentException("gain must be > 0, got " + gain);
    }
}