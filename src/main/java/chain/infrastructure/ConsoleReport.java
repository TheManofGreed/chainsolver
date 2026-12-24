package chain.infrastructure;

import chain.application.FindLongestChainUseCase.Solution;
import chain.domain.Fragment;
import chain.domain.OverlapGraph;

import java.util.List;
import java.util.stream.Collectors;

public final class ConsoleReport {
    private final String rendered;

    public ConsoleReport(Solution solution) {
        OverlapGraph graph = solution.graph();
        List<Fragment> fragments = graph.fragments();
        String fragmentSequence = solution.chain().indices().stream()
                .map(i -> fragments.get(i).digits())
                .collect(Collectors.joining(" → "));

        rendered = """
            Fragments: %d
            Edges: %d
            Acyclic: %b
            Solver: %s
            Result length: %d digits
            Fragments used: %d of %d

            Chain:
            %s

            Result:
            %s
            """.formatted(
                graph.size(),
                graph.edgeCount(),
                graph.isAcyclic(),
                solution.solverName(),
                solution.chain().length(),
                solution.chain().fragmentCount(),
                graph.size(),
                fragmentSequence,
                solution.chain().text());
    }

    public void print()   { System.out.print(rendered); }
    public String render() { return rendered; }
}
