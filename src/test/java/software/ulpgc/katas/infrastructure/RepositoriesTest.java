package software.ulpgc.katas.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonRepository;
import software.ulpgc.katas.architecture.PersonRepositoryException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoriesTest {
    private final PersonRepository sqlite = new SqlitePersonRepository(Path.of("data", "people.db"));
    private final PersonRepository file = new FilePersonRepository(Path.of("data", "people.tsv"));

    @Test
    void sqlite_reads_all_people_from_the_included_database() {
        List<Person> people = sqlite.loadAll();
        assertEquals(6, people.size());
        assertEquals(new Person(1, "Ana García", LocalDate.of(1998, 3, 14)), people.get(0));
    }

    @Test
    void sqlite_returns_people_born_since_a_year_ordered_by_birthday() {
        List<String> names = sqlite.loadBornSince(1998).stream().map(Person::name).toList();
        assertEquals(List.of("Ana García", "Lucía Hernández", "Luis Pérez", "Carlos Medina"), names);
    }

    @Test
    void sqlite_returns_empty_list_when_nobody_was_born_since_that_year() {
        assertTrue(sqlite.loadBornSince(2010).isEmpty());
    }

    @Test
    void sqlite_and_file_adapters_return_the_same_people() {
        assertEquals(sqlite.loadAll(), file.loadAll());
        assertEquals(sqlite.loadBornSince(1998), file.loadBornSince(1998));
    }

    @Test
    void sqlite_reports_a_missing_database_without_creating_it(@TempDir Path folder) {
        Path missing = folder.resolve("missing.db");
        PersonRepositoryException e = assertThrows(PersonRepositoryException.class,
                () -> new SqlitePersonRepository(missing).loadAll());
        assertTrue(e.getMessage().contains("No se encuentra la base de datos"));
        assertFalse(Files.exists(missing));
    }

    @Test
    void file_reports_a_missing_file(@TempDir Path folder) {
        Path missing = folder.resolve("missing.tsv");
        PersonRepositoryException e = assertThrows(PersonRepositoryException.class,
                () -> new FilePersonRepository(missing).loadAll());
        assertTrue(e.getMessage().contains("No se encuentra el fichero"));
    }
}
