CREATE TABLE IF NOT EXISTS people (
                                      id INTEGER NOT NULL PRIMARY KEY,
                                      name TEXT NOT NULL,
                                      birthday INTEGER NOT NULL
);

INSERT OR IGNORE INTO people (id, name, birthday) VALUES
    (1, 'Ada Lovelace', -4861324800),
    (2, 'Alan Turing', -1815350400),
    (3, 'Grace Hopper', -1989878400);