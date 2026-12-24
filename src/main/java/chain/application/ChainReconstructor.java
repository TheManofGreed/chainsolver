package chain.application;

import chain.domain.Chain;
import chain.domain.Fragment;
import chain.domain.Overlap;
import chain.domain.OverlapGraph;

import java.util.List;

final class ChainReconstructor {
    private ChainReconstructor() {}

    static Chain reconstruct(OverlapGraph graph, List<Integer> fragmentSequence) {
        if (fragmentSequence.isEmpty()) return Chain.empty();
        List<Fragment> fragments = graph.fragments();
        Fragment firstFragment = fragments.get(fragmentSequence.get(0));
        StringBuilder chainText = new StringBuilder(firstFragment.digits());
        for (int position = 1; position < fragmentSequence.size(); position++) {
            Fragment previousFragment = fragments.get(fragmentSequence.get(position - 1));
            Fragment currentFragment = fragments.get(fragmentSequence.get(position));
            int overlapLength = Overlap.minOverlap(previousFragment.digits(), currentFragment.digits());
            if (overlapLength <= 0) {
                throw new IllegalStateException(
                        "No overlap between " + previousFragment + " and " + currentFragment);
            }
            chainText.append(currentFragment.digits(), overlapLength, currentFragment.digits().length());
        }
        return Chain.of(fragmentSequence, chainText.toString());
    }
}
