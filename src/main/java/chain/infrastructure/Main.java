package chain.infrastructure;

import chain.application.FindLongestChainUseCase;
import chain.application.FragmentRepository;

import java.nio.file.Path;

public final class Main {
    static void main(String[] args) {
        Path path = args.length > 0 ? Path.of(args[0]) : Path.of("source.txt");
        int beamWidth = args.length > 1 ? Integer.parseInt(args[1]) : 500;

        FragmentRepository repository = new FileFragmentRepository(path);
        FindLongestChainUseCase useCase = new FindLongestChainUseCase(repository, beamWidth);

        FindLongestChainUseCase.Solution solution = useCase.execute();
        new ConsoleReport(solution).print();
    }
}