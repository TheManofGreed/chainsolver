package chain.infrastructure;

import chain.application.FragmentRepository;
import chain.domain.Fragment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FileFragmentRepository implements FragmentRepository {
    private final Path path;

    public FileFragmentRepository(Path path) {
        if (path == null) throw new IllegalArgumentException("path is required");
        this.path = path;
    }

    @Override
    public List<Fragment> loadAll() {
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            List<Fragment> fragments = new ArrayList<>();
            int index = 0;
            for (String line : lines) {
                String fragmentDigits = line.trim();
                if (fragmentDigits.isEmpty()) continue;
                fragments.add(new Fragment(index++, fragmentDigits));
            }
            return fragments;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + path, e);
        }
    }
}
