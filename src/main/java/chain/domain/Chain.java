package chain.domain;

import java.util.List;

public final class Chain {
    private final List<Integer> indices;
    private final String text;

    private Chain(List<Integer> indices, String text) {
        this.indices = List.copyOf(indices);
        this.text = text;
    }

    public static Chain of(List<Integer> indices, String text) { return new Chain(indices, text); }
    public static Chain empty() { return new Chain(List.of(), ""); }

    public List<Integer> indices() { return indices; }
    public String text()          { return text; }
    public int length()           { return text.length(); }
    public int fragmentCount()    { return indices.size(); }

    @Override public String toString() { return text; }
}