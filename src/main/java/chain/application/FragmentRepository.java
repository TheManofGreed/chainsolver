package chain.application;

import chain.domain.Fragment;
import java.util.List;

public interface FragmentRepository {
    List<Fragment> loadAll();
}