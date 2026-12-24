package chain.application;

import chain.domain.Chain;
import chain.domain.Fragment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FindLongestChainUseCaseTest {

    @Test
    void prefersLongerResultUsingFewerFragments() {
        List<String> input = List.of("4567", "12", "23");

        FindLongestChainUseCase.Solution solution = solve(input);
        assertEquals(4, solution.chain().length());
        assertEquals(1, solution.chain().fragmentCount());
        assertEquals(exhaustiveMaximumLength(input), solution.chain().length());
    }

    @Test
    void rejectsMoreFragmentsWhenTheirCombinedResultIsShorter() {
        List<String> input = List.of("987654", "12", "23", "34");

        FindLongestChainUseCase.Solution solution = solve(input);
        assertEquals(6, solution.chain().length());
        assertEquals(1, solution.chain().fragmentCount());
        assertEquals(exhaustiveMaximumLength(input), solution.chain().length());
    }

    @Test
    void acceptsAnyOfSeveralEqualLengthOptima() {
        List<String> input = List.of("1234", "5678", "9013");

        assertOptimalLength(input, 4);
    }

    @Test
    void choosesGlobalOptimumInsteadOfLargestImmediateGain() {
        // 11 -> 123456 adds 5 immediately, but 11 -> 12 -> 2345678
        // produces length 9, which is the global maximum.
        List<String> input = List.of("11", "123456", "12", "2345678");

        FindLongestChainUseCase.Solution solution = solve(input);
        assertEquals(9, solution.chain().length());
        assertEquals(exhaustiveMaximumLength(input), solution.chain().length());
        // The other route 0 -> 1 -> 3 has the same length, so either is valid.
    }

    @Test
    void fullyOverlappedFragmentDoesNotIncreaseResultLength() {
        List<String> input = List.of("1234", "34");

        FindLongestChainUseCase.Solution solution = solve(input);
        assertEquals(4, solution.chain().length());
        assertEquals(exhaustiveMaximumLength(input), solution.chain().length());
    }

    @Test
    @Timeout(2)
    void cyclicPositiveOverlapCandidatesTerminateAndUseEachFragmentOnce() {
        // Duplicate contents create cyclic candidate relationships; each input
        // fragment can still be used at most once.
        List<String> input = List.of("111", "111", "111");

        FindLongestChainUseCase.Solution solution = solve(input);
        assertTrue(solution.chain().fragmentCount() <= input.size());
        assertEquals(exhaustiveMaximumLength(input), solution.chain().length());
    }

    @Test
    void omittingContainedFragmentDoesNotBlockLaterLengthGain() {
        // "34" is fully contained as the suffix of "1234". Its overlap with
        // "456" is also available directly from "1234", so the optimum is 6.
        List<String> input = List.of("1234", "34", "456");

        FindLongestChainUseCase.Solution solution = solve(input);
        assertEquals(6, solution.chain().length());
        assertEquals(exhaustiveMaximumLength(input), solution.chain().length());
    }

    @Test
    void handlesSingleFragment() {
        assertOptimalLength(List.of("007148"), 6);
    }

    @Test
    void handlesEqualLengthDisconnectedFragments() {
        List<String> input = List.of("123", "456", "789");

        assertOptimalLength(input, 3);
    }

    @Test
    void handlesDisconnectedFragments() {
        List<String> input = List.of("123", "4567", "89013");

        assertOptimalLength(input, 5);
    }

    @Test
    void handlesOnlyZeroGainContainment() {
        List<String> input = List.of("1234", "34", "4");

        assertOptimalLength(input, 4);
    }

    @Test
    void handlesRepeatedFragments() {
        List<String> input = List.of("111", "111");

        assertOptimalLength(input, 5);
    }

    @Test
    void handlesMaximumPositiveOverlap() {
        List<String> input = List.of("12345", "123456");

        assertOptimalLength(input, 6);
    }

    @Test
    void handlesSeveralMaximumLengthChains() {
        List<String> input = List.of("1234", "5678", "9013");

        assertOptimalLength(input, 4);
    }

    @Test
    void handlesEmptyInput() {
        assertOptimalLength(List.of(), 0);
    }

    private static void assertOptimalLength(List<String> input, int expectedLength) {
        int optimalLength = exhaustiveMaximumLength(input);
        assertEquals(expectedLength, optimalLength,
                "The hand-computed expectation must agree with the independent oracle");
        Chain actual = solve(input).chain();
        assertEquals(expectedLength, actual.length());
        assertEquals(optimalLength, actual.length());
    }

    private static FindLongestChainUseCase.Solution solve(List<String> values) {
        List<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) fragments.add(new Fragment(i, values.get(i)));
        FragmentRepository repository = () -> List.copyOf(fragments);
        return new FindLongestChainUseCase(repository, 300).execute();
    }

    /** Exhaustively enumerates all simple paths using string overlaps, independently of the graph and solvers. */
    private static int exhaustiveMaximumLength(List<String> fragments) {
        int best = 0;
        for (int start = 0; start < fragments.size(); start++) {
            BitSet used = new BitSet(fragments.size());
            used.set(start);
            best = Math.max(best, enumerate(fragments, start, used, fragments.get(start).length()));
        }
        return best;
    }

    private static int enumerate(List<String> fragments, int last, BitSet used, int length) {
        int best = length;
        for (int next = 0; next < fragments.size(); next++) {
            if (used.get(next)) continue;
            int overlap = overlap(fragments.get(last), fragments.get(next));
            int gain = fragments.get(next).length() - overlap;
            if (overlap == 0 || gain <= 0) continue;
            used.set(next);
            best = Math.max(best, enumerate(fragments, next, used, length + gain));
            used.clear(next);
        }
        return best;
    }

    private static int overlap(String left, String right) {
        for (int size = 1; size <= Math.min(left.length(), right.length()); size++) {
            if (left.regionMatches(left.length() - size, right, 0, size)) return size;
        }
        return 0;
    }
}
