package software.ulpgc.katas.infrastructure.persistence.sql.dialects;

import software.ulpgc.katas.infrastructure.persistence.sql.SqlDialect;

public class MySqlDialect implements SqlDialect {
    private static final String CREATE_PEOPLE_TABLE = """
            CREATE TABLE IF NOT EXISTS `people` (
                `id` INT NOT NULL,
                `name` VARCHAR(255),
                `birthday` BIGINT,
                PRIMARY KEY (`id`)
            );
            """;

    private static final String UPSERT_PERSON = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE
                name = VALUES(name),
                birthday = VALUES(birthday)
            """;

    private static final String LOAD_ALL_PEOPLE = "SELECT id, name, birthday FROM people";

    private static final String LOAD_PERSON_BY_ID = "SELECT id, name, birthday FROM people WHERE id = ?";

    @Override
    public String createPersonTable() {
        return CREATE_PEOPLE_TABLE;
    }

    @Override
    public String upsertPerson() {
        return UPSERT_PERSON;
    }

    @Override
    public String loadAll() {
        return LOAD_ALL_PEOPLE;
    }

    @Override
    public String loadById() {
        return LOAD_PERSON_BY_ID;
    }
}