package Utils;

import MonsterStuff.Monster;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs against H2, an in-memory database, so no server is needed. */
class DatabaseConnectionTest {
    private DatabaseConnection db;

    @BeforeEach
    void setUp() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:h2:mem:;MODE=PostgreSQL");
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE pokemon (number INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE,"
                    + " hp INTEGER NOT NULL, attack INTEGER NOT NULL, defense INTEGER NOT NULL,"
                    + " special INTEGER NOT NULL, speed INTEGER NOT NULL,"
                    + " typeOne INTEGER NOT NULL, typeTwo INTEGER NOT NULL)");
            statement.execute("INSERT INTO pokemon VALUES (25, 'pikachu', 35, 55, 40, 50, 90, 3, 15)");
        }
        db = new DatabaseConnection(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        db.close();
    }

    @Test
    void findsAPokemonByNumberOrName() throws SQLException {
        Monster expected = new Monster(35, 55, 40, 50, 90, 3, 15, 50, "pikachu");

        assertEquals(Optional.of(expected), db.findMonster(25, 50));
        assertEquals(Optional.of(expected), db.findMonster("pikachu", 50));
    }

    @Test
    void anUnknownPokemonIsEmpty() throws SQLException {
        assertFalse(db.findMonster(999, 50).isPresent());
        assertFalse(db.findMonster("missingno", 50).isPresent());
    }

    @Test
    void sqlInANameIsJustText() throws SQLException {
        assertFalse(db.findMonster("' OR '1'='1", 50).isPresent());
        assertFalse(db.findMonster("'; DROP TABLE pokemon; --", 50).isPresent());
        assertTrue(db.findMonster("pikachu", 50).isPresent());
    }

    @Test
    void saysWhichSettingIsMissing() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> DatabaseConnection.connect(Collections.emptyMap()));

        assertEquals("Set POKEMAVEN_DB_URL to connect to the database.", error.getMessage());
    }
}
