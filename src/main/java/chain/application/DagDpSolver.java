package chain.application;

import chain.domain.Chain;
import chain.domain.Edge;
import chain.domain.Fragment;
import chain.domain.OverlapGraph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Finds the longest chain exactly when the overlap graph is acyclic. */
public final class DagDpSolver implements ChainSolver {
    @Override public String name() { return "DagDp"; }

    @Override
    public Chain solve(OverlapGraph graph) {
        List<Integer> topologicalOrder = graph.topologicalOrder()
                .orElseThrow(() -> new IllegalStateException(
                        "DagDpSolver requires an acyclic graph; graph has cycles"));

        List<Fragment> fragments = graph.fragments();
        int fragmentCount = fragments.size();
        if (fragmentCount == 0) return Chain.empty();

        int[] longestLengthFrom = new int[fragmentCount];
        int[] nextFragment = new int[fragmentCount];
        Arrays.fill(nextFragment, -1);

        // Each value is the best result length starting from that fragment.
        for (int orderIndex = topologicalOrder.size() - 1; orderIndex >= 0; orderIndex--) {
            int fragmentIndex = topologicalOrder.get(orderIndex);
            int bestLength = fragments.get(fragmentIndex).length();
            int bestNextFragment = -1;
            for (Edge edge : graph.edgesFrom(fragmentIndex)) {
                int nextIndex = edge.to();
                int candidateLength = fragments.get(fragmentIndex).length()
                        + longestLengthFrom[nextIndex] - edge.overlap().length();
                if (candidateLength > bestLength) {
                    bestLength = candidateLength;
                    bestNextFragment = nextIndex;
                }
            }
            longestLengthFrom[fragmentIndex] = bestLength;
            nextFragment[fragmentIndex] = bestNextFragment;
        }

        int startFragment = 0;
        for (int fragmentIndex = 1; fragmentIndex < fragmentCount; fragmentIndex++) {
            if (longestLengthFrom[fragmentIndex] > longestLengthFrom[startFragment]) {
                startFragment = fragmentIndex;
            }
        }

        List<Integer> sequence = new ArrayList<>();
        for (int fragmentIndex = startFragment; fragmentIndex != -1;
             fragmentIndex = nextFragment[fragmentIndex]) {
            sequence.add(fragmentIndex);
        }
        return ChainReconstructor.reconstruct(graph, sequence);
    }
}
