package chain.application;

import chain.domain.OverlapGraph;

public final class SolverFactory {
    private SolverFactory() {}

    public static ChainSolver beam(int width) { return new BeamSearchSolver(width); }
    public static ChainSolver dagDp()         { return new DagDpSolver(); }
    public static ChainSolver greedy()        { return new GreedySolver(); }

    /** Uses exact dynamic programming for a DAG and beam search otherwise. */
    public static ChainSolver bestFor(OverlapGraph graph, int beamWidth) {
        return graph.isAcyclic() ? new DagDpSolver() : new BeamSearchSolver(beamWidth);
    }
}
