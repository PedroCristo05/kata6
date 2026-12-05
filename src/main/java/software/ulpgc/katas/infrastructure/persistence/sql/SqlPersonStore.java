package software.ulpgc.katas.infrastructure.persistence.sql;

import software.ulpgc.katas.architecture.domain.Person;
import software.ulpgc.katas.architecture.domain.StoreException;
import software.ulpgc.katas.architecture.ports.PersonStore;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlPersonStore implements PersonStore {

    private final Connection connection;
    private final SqlDialect dialect;
    private final PreparedStatement upsertStatement;
    private final PreparedStatement loadAllStatement;
    private final PreparedStatement loadByIdStatement;

    public SqlPersonStore(Connection connection, SqlDialect dialect) {
        try {
            this.connection = connection;
            this.connection.setAutoCommit(false);
            this.dialect = dialect;
            try (Statement initStatement = connection.createStatement()){
                initStatement.execute(dialect.createPersonTable());
            }
            this.connection.commit();
            this.upsertStatement = connection.prepareStatement(dialect.upsertPerson());
            this.loadAllStatement = connection.prepareStatement(dialect.loadAll());
            this.loadByIdStatement = connection.prepareStatement(dialect.loadById());
        } catch (SQLException e) {
            throw new StoreException("Error al inicializar la base de datos SQL: " + e.getMessage(), e);
        }

    }

    @Override
    public List<Person> loadAll() {
        try (ResultSet resultSet = loadAllStatement.executeQuery()){
            return readPeople(resultSet);
        } catch (SQLException e) {
            throw new StoreException("Error al consultar todas las personas en la base de datos.", e);
        }
    }


    @Override
    public Optional<Person> load(int id) {
        try {
            loadByIdStatement.setInt(1, id);
            try (ResultSet resultSet = loadByIdStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(readPerson(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new StoreException("Error al buscar la persona con ID " + id, e);
        }
    }

    @Override
    public void store(Person person) {
        try {
            save(person);
            connection.commit();
        } catch (SQLException e) {
            throw new StoreException("Error al guardar la persona: " +person.name(), e);
        }
    }

    @Override
    public void store(List<Person> people) {
        try {
            for (Person person : people) {
                save(person);
            }
            connection.commit();
        } catch (SQLException e) {
            rollbackQuitely();
            throw new StoreException("Error al guardar el lote de personas en la base de datos.", e);
        }
    }


    private void save(Person person) throws SQLException {
        upsertStatement.setInt(1, person.id());
        upsertStatement.setString(2, person.name());
        upsertStatement.setLong(3, person.birthday().getEpochSecond());
        upsertStatement.addBatch();
    }

    private void rollbackQuitely() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {}
    }


    @Override
    public void close() throws IOException {
        try {
            upsertStatement.close();
            loadAllStatement.close();
            loadByIdStatement.close();
            connection.close();
        } catch (SQLException e) {
            throw new StoreException("Error al cerrar los recursos de la base de datos.", e);
        }
    }

    private List<Person> readPeople(ResultSet resultSet) throws SQLException{
        List<Person> result = new ArrayList<>();
        while (resultSet.next()) {
            result.add(readPerson(resultSet));
        }
        return result;
    }

    private Person readPerson(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                Instant.ofEpochSecond(resultSet.getLong("birthday"))
        );
    }
}
