package software.ulpgc.katas.architecture;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class PeopleService {
    private final PersonRepository repository;

    public PeopleService(PersonRepository repository) {
        this.repository = repository;
    }

    public Summary summary() {
        List<Person> people = repository.loadAll();
        return new Summary(
                people,
                people.stream().min(Comparator.comparing(Person::birthday)),
                people.stream().max(Comparator.comparing(Person::birthday))
        );
    }

    public List<Person> bornSince(int year) {
        return repository.loadBornSince(year);
    }

    public record Summary(List<Person> people, Optional<Person> oldest, Optional<Person> youngest) {
    }
}