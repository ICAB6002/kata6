package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonRepository;
import software.ulpgc.katas.architecture.PersonRepositoryException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FilePersonRepository implements PersonRepository {
    private final Path file;

    public FilePersonRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Person> loadAll() {
        if (Files.notExists(file)) {
            throw new PersonRepositoryException("No se encuentra el fichero " + file, null);
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return reader.lines()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(this::personIn)
                    .toList();
        } catch (IOException | UncheckedIOException e) {
            throw new PersonRepositoryException("Error al leer el fichero " + file + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Person> load(int id) {
        return loadAll().stream()
                .filter(person -> person.id() == id)
                .findFirst();
    }

    private Person personIn(String line) {
        try {
            String[] fields = line.split("\t");
            return new Person(Integer.parseInt(fields[0]), fields[1], LocalDate.parse(fields[2]));
        } catch (RuntimeException e) {
            throw new PersonRepositoryException("Línea con formato incorrecto en " + file + ": " + line, e);
        }
    }
}