package chain.application;

import chain.domain.Chain;
import chain.domain.Fragment;
import chain.domain.Overlap;
import chain.domain.OverlapGraph;

import java.util.HashSet;
import java.util.List;

public final class FindLongestChainUseCase {
    private final FragmentRepository repository;
    private final int beamWidth;

    public FindLongestChainUseCase(FragmentRepository repository, int beamWidth) {
        if (repository == null) throw new IllegalArgumentException("repository is required");
        if (beamWidth < 1) throw new IllegalArgumentException("beamWidth must be >= 1");
        this.repository = repository;
        this.beamWidth = beamWidth;
    }

    public Solution execute() {
        List<Fragment> fragments = repository.loadAll();
        OverlapGraph graph = OverlapGraph.build(fragments);
        ChainSolver solver = SolverFactory.bestFor(graph, beamWidth);
        Chain chain = solver.solve(graph);
        validate(graph, chain);
        return new Solution(graph, chain, solver.name());
    }

    private void validate(OverlapGraph graph, Chain chain) {
        List<Integer> fragmentIndices = chain.indices();
        if (new HashSet<>(fragmentIndices).size() != fragmentIndices.size())
            throw new IllegalStateException("Chain uses a fragment more than once");
        List<Fragment> fragments = graph.fragments();
        for (int position = 1; position < fragmentIndices.size(); position++) {
            Fragment previousFragment = fragments.get(fragmentIndices.get(position - 1));
            Fragment currentFragment = fragments.get(fragmentIndices.get(position));
            if (Overlap.minOverlap(previousFragment.digits(), currentFragment.digits()) <= 0) {
                throw new IllegalStateException("Invalid overlap at position " + position);
            }
        }
    }

    public record Solution(OverlapGraph graph, Chain chain, String solverName) {}
}
