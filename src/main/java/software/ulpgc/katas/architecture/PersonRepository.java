package software.ulpgc.katas.architecture;

import java.util.List;

public interface PersonRepository {
    List<Person> loadAll();
    List<Person> loadBornSince(int year);
}