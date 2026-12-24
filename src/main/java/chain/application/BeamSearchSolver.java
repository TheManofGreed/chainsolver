package chain.application;

import chain.domain.Chain;
import chain.domain.Edge;
import chain.domain.Fragment;
import chain.domain.OverlapGraph;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Searches cyclic overlap graphs while keeping only the highest-scoring states at each step. */
public final class BeamSearchSolver implements ChainSolver {
    private final int beamWidth;

    public BeamSearchSolver(int beamWidth) {
        if (beamWidth < 1)
            throw new IllegalArgumentException("beamWidth must be >= 1, got " + beamWidth);
        this.beamWidth = beamWidth;
    }

    @Override public String name() { return "BeamSearch(width=" + beamWidth + ")"; }

    @Override
    public Chain solve(OverlapGraph graph) {
        List<Fragment> fragments = graph.fragments();
        int fragmentCount = fragments.size();
        if (fragmentCount == 0) return Chain.empty();

        List<SearchState> beam = new ArrayList<>(fragmentCount);
        for (int fragmentIndex = 0; fragmentIndex < fragmentCount; fragmentIndex++) {
            BitSet usedFragments = new BitSet(fragmentCount);
            usedFragments.set(fragmentIndex);
            beam.add(new SearchState(
                    fragments.get(fragmentIndex).length(), fragmentIndex, usedFragments, List.of(fragmentIndex)));
        }
        beam.sort(SearchState.BY_LENGTH_DESC);
        beam = new ArrayList<>(beam.subList(0, Math.min(beamWidth, beam.size())));

        SearchState best = beam.get(0);
        Map<SearchStateKey, Integer> bestLengthByState = new HashMap<>();
        for (SearchState state : beam) {
            bestLengthByState.put(new SearchStateKey(state.usedFragments, state.lastFragmentIndex),
                    state.totalLength);
        }

        while (true) {
            List<SearchState> candidates = new ArrayList<>();
            for (SearchState state : beam) {
                for (Edge edge : graph.edgesFrom(state.lastFragmentIndex)) {
                    if (state.usedFragments.get(edge.to())) continue;
                    BitSet usedFragments = (BitSet) state.usedFragments.clone();
                    usedFragments.set(edge.to());
                    List<Integer> sequence = new ArrayList<>(state.fragmentSequence);
                    sequence.add(edge.to());
                    candidates.add(new SearchState(
                            state.totalLength + edge.gain(), edge.to(), usedFragments, sequence));
                }
            }
            if (candidates.isEmpty()) break;

            candidates.sort(SearchState.BY_LENGTH_DESC);
            List<SearchState> nextBeam = new ArrayList<>();
            for (SearchState candidate : candidates) {
                SearchStateKey key = new SearchStateKey(candidate.usedFragments, candidate.lastFragmentIndex);
                Integer previousBestLength = bestLengthByState.get(key);
                if (previousBestLength != null && previousBestLength >= candidate.totalLength) continue;
                bestLengthByState.put(key, candidate.totalLength);
                nextBeam.add(candidate);
                if (nextBeam.size() >= beamWidth) break;
            }
            if (nextBeam.isEmpty()) break;
            if (nextBeam.get(0).totalLength > best.totalLength) best = nextBeam.get(0);
            beam = nextBeam;
        }
        return ChainReconstructor.reconstruct(graph, best.fragmentSequence);
    }

    private static final class SearchState {
        static final Comparator<SearchState> BY_LENGTH_DESC =
                Comparator.comparingInt((SearchState state) -> state.totalLength).reversed();
        final int totalLength;
        final int lastFragmentIndex;
        final BitSet usedFragments;
        final List<Integer> fragmentSequence;

        SearchState(int totalLength, int lastFragmentIndex, BitSet usedFragments, List<Integer> fragmentSequence) {
            this.totalLength = totalLength;
            this.lastFragmentIndex = lastFragmentIndex;
            this.usedFragments = usedFragments;
            this.fragmentSequence = fragmentSequence;
        }
    }

    private static final class SearchStateKey {
        final BitSet usedFragments;
        final int lastFragmentIndex;

        SearchStateKey(BitSet usedFragments, int lastFragmentIndex) {
            this.usedFragments = (BitSet) usedFragments.clone();
            this.lastFragmentIndex = lastFragmentIndex;
        }

        @Override public boolean equals(Object o) {
            return o instanceof SearchStateKey key
                    && lastFragmentIndex == key.lastFragmentIndex
                    && usedFragments.equals(key.usedFragments);
        }

        @Override public int hashCode() { return 31 * lastFragmentIndex + usedFragments.hashCode(); }
    }
}
