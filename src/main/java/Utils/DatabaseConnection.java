package Utils;

import MonsterStuff.Monster;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

/**
 * An example of how the game could read Pokemon from PostgreSQL. Nothing uses it today: the game
 * gets its data from {@link PokeData} instead.
 *
 * <p>The connection details come from environment variables, so they never belong in the code:
 * <ul>
 *   <li>POKEMAVEN_DB_URL, such as jdbc:postgresql://localhost/pokemaven
 *   <li>POKEMAVEN_DB_USER
 *   <li>POKEMAVEN_DB_PASSWORD
 * </ul>
 *
 * <p>It expects this table, with types numbered as in {@link Types}:
 * <pre>
 * CREATE TABLE pokemon (
 *     number  INTEGER PRIMARY KEY,
 *     name    TEXT NOT NULL UNIQUE,
 *     hp      INTEGER NOT NULL,
 *     attack  INTEGER NOT NULL,
 *     defense INTEGER NOT NULL,
 *     special INTEGER NOT NULL,
 *     speed   INTEGER NOT NULL,
 *     typeOne INTEGER NOT NULL,
 *     typeTwo INTEGER NOT NULL
 * );
 * </pre>
 *
 * <p>To use it:
 * <pre>
 * try (DatabaseConnection db = DatabaseConnection.fromEnvironment()) {
 *     Optional&lt;Monster&gt; pikachu = db.findMonster("pikachu", 50);
 * }
 * </pre>
 */
public class DatabaseConnection implements AutoCloseable {
    private final Connection db;

    public DatabaseConnection(Connection db) {
        this.db = db;
    }

    public static DatabaseConnection fromEnvironment() throws SQLException {
        return connect(System.getenv());
    }

    static DatabaseConnection connect(Map<String, String> settings) throws SQLException {
        return new DatabaseConnection(DriverManager.getConnection(
                require(settings, "POKEMAVEN_DB_URL"),
                require(settings, "POKEMAVEN_DB_USER"),
                require(settings, "POKEMAVEN_DB_PASSWORD")));
    }

    private static String require(Map<String, String> settings, String name) {
        String value = settings.get(name);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Set " + name + " to connect to the database.");
        }
        return value;
    }

    /** Empty if there is no Pokemon with that number. */
    public Optional<Monster> findMonster(int number, int level) throws SQLException {
        try (PreparedStatement query = db.prepareStatement("SELECT * FROM pokemon WHERE number = ?")) {
            query.setInt(1, number);
            return readMonster(query, level);
        }
    }

    /** Empty if there is no Pokemon with that name. */
    public Optional<Monster> findMonster(String name, int level) throws SQLException {
        // The name is sent separately from the SQL, so nothing in it can change the query
        try (PreparedStatement query = db.prepareStatement("SELECT * FROM pokemon WHERE name = ?")) {
            query.setString(1, name);
            return readMonster(query, level);
        }
    }

    private static Optional<Monster> readMonster(PreparedStatement query, int level) throws SQLException {
        try (ResultSet row = query.executeQuery()) {
            if (!row.next()) {
                return Optional.empty();
            }
            return Optional.of(new Monster(
                    row.getInt("hp"),
                    row.getInt("attack"),
                    row.getInt("defense"),
                    row.getInt("special"),
                    row.getInt("speed"),
                    row.getInt("typeOne"),
                    row.getInt("typeTwo"),
                    level,
                    row.getString("name")));
        }
    }

    @Override
    public void close() throws SQLException {
        db.close();
    }
}
