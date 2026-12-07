package software.ulpgc.katas.architecture;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {
    List<Person> loadAll();
    Optional<Person> load(int id);
}
