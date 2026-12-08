package software.ulpgc.katas.architecture;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeopleServiceTest {
    private static final Person ANA = new Person(1, "Ana", LocalDate.of(1998, 3, 14));
    private static final Person LUIS = new Person(2, "Luis", LocalDate.of(2001, 7, 2));
    private static final Person MARTA = new Person(3, "Marta", LocalDate.of(1995, 11, 23));

    @Test
    void summary_finds_the_oldest_and_the_youngest() {
        PeopleService.Summary summary = new PeopleService(repositoryWith(List.of(ANA, LUIS, MARTA))).summary();
        assertEquals(3, summary.people().size());
        assertEquals(MARTA, summary.oldest().orElseThrow());
        assertEquals(LUIS, summary.youngest().orElseThrow());
    }

    @Test
    void summary_of_an_empty_repository_has_no_oldest_nor_youngest() {
        PeopleService.Summary summary = new PeopleService(repositoryWith(List.of())).summary();
        assertTrue(summary.oldest().isEmpty());
        assertTrue(summary.youngest().isEmpty());
    }

    private static PersonRepository repositoryWith(List<Person> people) {
        return new PersonRepository() {
            @Override
            public List<Person> loadAll() {
                return people;
            }

            @Override
            public List<Person> loadBornSince(int year) {
                return people.stream().filter(person -> person.birthday().getYear() >= year).toList();
            }
        };
    }
}
