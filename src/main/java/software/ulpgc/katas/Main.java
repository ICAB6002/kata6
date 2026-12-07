package software.ulpgc.katas;

import software.ulpgc.katas.architecture.PeopleService;
import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonRepository;
import software.ulpgc.katas.architecture.PersonRepositoryException;
import software.ulpgc.katas.infrastructure.FilePersonRepository;
import software.ulpgc.katas.infrastructure.SqlitePersonRepository;

import java.nio.file.Path;
import java.util.Optional;

public class Main {
    private static final Path DATABASE = Path.of("data", "people.db");
    private static final Path FILE = Path.of("data", "people.tsv");

    static void main(String[] args) {
        String source = args.length > 0 ? args[0] : "sqlite";
        try {
            int id = args.length > 1 ? Integer.parseInt(args[1]) : 3;
            PeopleService service = new PeopleService(repositoryFor(source));
            System.out.println("Origen de datos: " + source);
            show(service.summary());
            show(id, service.find(id));
        } catch (NumberFormatException e) {
            System.err.println("Error: el id debe ser un número: " + args[1]);
        } catch (PersonRepositoryException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static PersonRepository repositoryFor(String source) {
        return switch (source) {
            case "sqlite" -> new SqlitePersonRepository(DATABASE);
            case "file" -> new FilePersonRepository(FILE);
            default -> throw new IllegalArgumentException("origen desconocido '" + source + "' (usa sqlite o file)");
        };
    }

    private static void show(PeopleService.Summary summary) {
        System.out.println();
        System.out.println("Personas (" + summary.people().size() + "):");
        for (Person person : summary.people()) {
            System.out.printf("  %d  %-18s %s%n", person.id(), person.name(), person.birthday());
        }
        System.out.println();
        System.out.println("Mayor:     " + summary.oldest().map(Main::describe).orElse("-"));
        System.out.println("Más joven: " + summary.youngest().map(Main::describe).orElse("-"));
    }

    private static void show(int id, Optional<Person> person) {
        System.out.println();
        System.out.println("Persona con id " + id + ": " + person.map(Main::describe).orElse("no existe"));
    }

    private static String describe(Person person) {
        return person.name() + " (" + person.birthday() + ")";
    }
}