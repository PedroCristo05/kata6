package software.ulpgc.katas;

import software.ulpgc.katas.architecture.domain.Person;
import software.ulpgc.katas.architecture.domain.StoreException;
import software.ulpgc.katas.architecture.ports.PersonDisplay;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.architecture.usecases.ConsultPeopleUseCase;
import software.ulpgc.katas.infrastructure.persistence.memory.InMemoryPersonStore;
import software.ulpgc.katas.infrastructure.persistence.sql.SqlPersonStore;
import software.ulpgc.katas.infrastructure.persistence.sql.dialects.MySqlDialect;
import software.ulpgc.katas.infrastructure.persistence.sql.dialects.SqliteDialect;
import software.ulpgc.katas.infrastructure.presentation.ConsolePersonDisplay;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

public class Main {
    private static final String SQLITE_URL = "jdbc:sqlite:db/sqlite/people.db";
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/people";

    public static void main(String[] args) {
        PersonDisplay display = new ConsolePersonDisplay();

        System.out.println("=== 1. Consulta desde SQLite (db/sqlite/people.db) ===");
        try (Connection connection = DriverManager.getConnection(SQLITE_URL);
             PersonStore sqliteStore = new SqlPersonStore(connection, new SqliteDialect())) {
            new ConsultPeopleUseCase(sqliteStore, display).execute(2);
        } catch (SQLException | IOException | StoreException e) {
            display.showError("Fallo al conectar con SQLite: " + e.getMessage());
        }

        System.out.println("\n=== 2. Sustitución por adaptador en memoria (InMemoryPersonStore) ===");
        List<Person> seed = List.of(
                new Person(10, "Margaret Hamilton", Instant.parse("1936-08-17T00:00:00Z")),
                new Person(11, "Dennis Ritchie", Instant.parse("1941-09-09T00:00:00Z"))
        );
        try (PersonStore memoryStore = new InMemoryPersonStore(seed)) {
            new ConsultPeopleUseCase(memoryStore, display).execute(10);
        } catch (IOException | StoreException e) {
            display.showError(e.getMessage());
        }

        System.out.println("\n=== 3. Prueba de error controlado (ruta de BD ausente) ===");
        String brokenSqliteUrl = "jdbc:sqlite:db/carpeta_inexistente/missing.db";
        try (Connection brokenConn = DriverManager.getConnection(brokenSqliteUrl);
             PersonStore brokenStore = new SqlPersonStore(brokenConn, new SqliteDialect())) {
            new ConsultPeopleUseCase(brokenStore, display).execute(1);
        } catch (SQLException | IOException | StoreException e) {
            display.showError("Conexión fallida controlada -> " + e.getMessage());
        }
    }

    @SuppressWarnings("unused")
    private static void syncSqliteToMySql(PersonDisplay display) {
        try (Connection source = DriverManager.getConnection(SQLITE_URL);
             Connection target = DriverManager.getConnection(MYSQL_URL, "user", "1234");
             PersonStore sourceStore = new SqlPersonStore(source, new SqliteDialect());
             PersonStore targetStore = new SqlPersonStore(target, new MySqlDialect())) {
            targetStore.store(sourceStore.loadAll());
            new ConsultPeopleUseCase(targetStore, display).execute(1);
        } catch (SQLException | IOException | StoreException e) {
            display.showError("Fallo en migración SQLite -> MySQL: " + e.getMessage());
        }
    }
}