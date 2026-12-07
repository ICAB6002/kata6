package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonRepository;
import software.ulpgc.katas.architecture.PersonRepositoryException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlitePersonRepository implements PersonRepository {
    private static final String SELECT_ALL = "SELECT id, name, birthday FROM people ORDER BY id";
    private static final String SELECT_BY_ID = "SELECT id, name, birthday FROM people WHERE id = ?";

    private final Path database;

    public SqlitePersonRepository(Path database) {
        this.database = database;
    }

    @Override
    public List<Person> loadAll() {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            return peopleIn(resultSet);
        } catch (SQLException e) {
            throw new PersonRepositoryException("Error al leer las personas de " + database + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Person> load(int id) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return peopleIn(resultSet).stream().findFirst();
            }
        } catch (SQLException e) {
            throw new PersonRepositoryException("Error al buscar la persona " + id + " en " + database + ": " + e.getMessage(), e);
        }
    }

    private Connection connect() throws SQLException {
        if (Files.notExists(database)) {
            throw new PersonRepositoryException("No se encuentra la base de datos " + database, null);
        }
        return DriverManager.getConnection("jdbc:sqlite:" + database);
    }

    private List<Person> peopleIn(ResultSet resultSet) throws SQLException {
        List<Person> people = new ArrayList<>();
        while (resultSet.next()) {
            people.add(personIn(resultSet));
        }
        return people;
    }

    private Person personIn(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                LocalDate.parse(resultSet.getString("birthday"))
        );
    }
}