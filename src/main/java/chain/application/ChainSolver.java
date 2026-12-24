package chain.application;

import chain.domain.Chain;
import chain.domain.OverlapGraph;

public interface ChainSolver {
    Chain solve(OverlapGraph graph);
    String name();
}