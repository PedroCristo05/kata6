package software.ulpgc.katas.infrastructure.persistence.sql;

public interface SqlDialect {
    String createPersonTable();

    String upsertPerson();

    String loadAll();

    String loadById();
}
