package chain.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class OverlapGraph {
    private final List<Fragment> fragments;
    private final List<List<Edge>> adjacency;

    private OverlapGraph(List<Fragment> fragments, List<List<Edge>> adjacency) {
        this.fragments = List.copyOf(fragments);
        this.adjacency = adjacency.stream().map(List::copyOf).toList();
    }

    public static OverlapGraph build(List<Fragment> fragments) {
        int fragmentCount = fragments.size();
        List<List<Edge>> outgoingEdges = new ArrayList<>(fragmentCount);
        for (int i = 0; i < fragmentCount; i++) outgoingEdges.add(new ArrayList<>());

        Map<String, List<PrefixMatch>> fragmentsByPrefix = new HashMap<>();
        for (int targetIndex = 0; targetIndex < fragmentCount; targetIndex++) {
            String targetDigits = fragments.get(targetIndex).digits();
            // A full-prefix overlap adds no digits and is intentionally not an edge.
            for (int prefixLength = 1; prefixLength < targetDigits.length(); prefixLength++) {
                fragmentsByPrefix.computeIfAbsent(targetDigits.substring(0, prefixLength),
                                ignored -> new ArrayList<>())
                        .add(new PrefixMatch(targetIndex, prefixLength));
            }
        }

        for (int sourceIndex = 0; sourceIndex < fragmentCount; sourceIndex++) {
            String sourceDigits = fragments.get(sourceIndex).digits();
            Map<Integer, Integer> smallestOverlapByTarget = new HashMap<>();
            for (int overlapLength = 1; overlapLength <= sourceDigits.length(); overlapLength++) {
                List<PrefixMatch> matchingPrefixes = fragmentsByPrefix.get(
                        sourceDigits.substring(sourceDigits.length() - overlapLength));
                if (matchingPrefixes == null) continue;
                for (PrefixMatch prefixMatch : matchingPrefixes) {
                    int targetIndex = prefixMatch.fragmentIndex();
                    int prefixLength = prefixMatch.prefixLength();
                    if (targetIndex == sourceIndex || prefixLength != overlapLength) continue;
                    // The shortest valid overlap gives this transition the largest length gain.
                    smallestOverlapByTarget.merge(targetIndex, overlapLength, Math::min);
                }
            }
            for (Map.Entry<Integer, Integer> overlapByTarget : smallestOverlapByTarget.entrySet()) {
                int targetIndex = overlapByTarget.getKey();
                int overlapLength = overlapByTarget.getValue();
                int gain = fragments.get(targetIndex).length() - overlapLength;
                outgoingEdges.get(sourceIndex).add(
                        new Edge(sourceIndex, targetIndex, new Overlap(overlapLength), gain));
            }
            outgoingEdges.get(sourceIndex).sort(Comparator.comparingInt((Edge edge) -> -edge.gain()));
        }
        return new OverlapGraph(fragments, outgoingEdges);
    }

    public List<Fragment> fragments()   { return fragments; }
    public Fragment fragment(int i)     { return fragments.get(i); }
    public List<Edge> edgesFrom(int i)  { return adjacency.get(i); }
    public int size()                   { return fragments.size(); }
    public int edgeCount()              { return adjacency.stream().mapToInt(List::size).sum(); }

    public Optional<List<Integer>> topologicalOrder() {
        int fragmentCount = fragments.size();
        int[] incomingEdgeCount = new int[fragmentCount];
        for (int sourceIndex = 0; sourceIndex < fragmentCount; sourceIndex++) {
            for (Edge edge : adjacency.get(sourceIndex)) incomingEdgeCount[edge.to()]++;
        }
        Deque<Integer> readyFragments = new ArrayDeque<>();
        for (int fragmentIndex = 0; fragmentIndex < fragmentCount; fragmentIndex++) {
            if (incomingEdgeCount[fragmentIndex] == 0) readyFragments.add(fragmentIndex);
        }
        List<Integer> topologicalOrder = new ArrayList<>(fragmentCount);
        while (!readyFragments.isEmpty()) {
            int currentFragment = readyFragments.poll();
            topologicalOrder.add(currentFragment);
            for (Edge edge : adjacency.get(currentFragment)) {
                if (--incomingEdgeCount[edge.to()] == 0) readyFragments.add(edge.to());
            }
        }
        return topologicalOrder.size() == fragmentCount
                ? Optional.of(topologicalOrder)
                : Optional.empty();
    }

    public boolean isAcyclic() { return topologicalOrder().isPresent(); }

    private record PrefixMatch(int fragmentIndex, int prefixLength) {}
}
