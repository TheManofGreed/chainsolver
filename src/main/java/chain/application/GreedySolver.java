package chain.application;

import chain.domain.Chain;
import chain.domain.Edge;
import chain.domain.Fragment;
import chain.domain.Overlap;
import chain.domain.OverlapGraph;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

/** Greedily takes the highest-gain next fragment from each start and keeps the longest result. */
public final class GreedySolver implements ChainSolver {
    @Override public String name() { return "Greedy"; }

    @Override
    public Chain solve(OverlapGraph graph) {
        List<Fragment> fragments = graph.fragments();
        int fragmentCount = fragments.size();
        if (fragmentCount == 0) return Chain.empty();

        List<Integer> longestSequence = List.of();
        int longestLength = -1;
        for (int startFragment = 0; startFragment < fragmentCount; startFragment++) {
            List<Integer> sequence = greedyFrom(graph, startFragment);
            int sequenceLength = chainLength(graph, sequence);
            if (sequenceLength > longestLength) {
                longestLength = sequenceLength;
                longestSequence = sequence;
            }
        }
        return ChainReconstructor.reconstruct(graph, longestSequence);
    }

    private List<Integer> greedyFrom(OverlapGraph graph, int start) {
        BitSet usedFragments = new BitSet();
        usedFragments.set(start);
        List<Integer> sequence = new ArrayList<>();
        sequence.add(start);
        int lastFragment = start;
        while (true) {
            Edge bestEdge = null;
            for (Edge edge : graph.edgesFrom(lastFragment)) {
                if (usedFragments.get(edge.to())) continue;
                if (bestEdge == null || edge.gain() > bestEdge.gain()) bestEdge = edge;
            }
            if (bestEdge == null) break;
            usedFragments.set(bestEdge.to());
            sequence.add(bestEdge.to());
            lastFragment = bestEdge.to();
        }
        return sequence;
    }

    private int chainLength(OverlapGraph graph, List<Integer> sequence) {
        List<Fragment> fragments = graph.fragments();
        int totalLength = fragments.get(sequence.get(0)).length();
        for (int position = 1; position < sequence.size(); position++) {
            int overlapLength = Overlap.minOverlap(
                    fragments.get(sequence.get(position - 1)).digits(),
                    fragments.get(sequence.get(position)).digits());
            totalLength += fragments.get(sequence.get(position)).length() - overlapLength;
        }
        return totalLength;
    }
}
