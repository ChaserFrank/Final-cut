package com.marquee.db;

import com.marquee.db.transactions.TransactionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MigrationRunnerTest {
    private static final List<String> BASELINE_MIGRATIONS = List.of(
            "001_create_films.sql",
            "002_create_genres.sql",
            "003_create_film_genres.sql",
            "004_create_screenings.sql"
    );

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;

    @BeforeEach
    void setUp() throws Exception {
        databaseManager = new DatabaseManager(tempDir.resolve("migrations.db"));
    }

    @Test
    void appliesAllMigrationsOnceAndRecordsTheirVersions() throws Exception {
        MigrationRunner runner = new MigrationRunner(databaseManager);

        runner.applyPendingMigrations();
        runner.applyPendingMigrations();

        assertEquals(5, countRows("schema_migrations"));
        assertTrue(tableExists("films"));
        assertTrue(tableExists("genres"));
        assertTrue(tableExists("film_genres"));
        assertTrue(tableExists("screenings"));
        assertTrue(columnExists("screenings", "screening_room"));
    }

    @Test
    void evolutionMigrationPreservesExistingScreeningAndAddsDefaultRoom() throws Exception {
        MigrationRunner runner = new MigrationRunner(databaseManager);
        runner.applyMigrations(BASELINE_MIGRATIONS);

        long filmId;
        long screeningId;
        try (Connection connection = databaseManager.getConnection()) {
            try (PreparedStatement film = connection.prepareStatement(
                    "INSERT INTO films (title, year) VALUES (?, ?)")) {
                film.setString(1, "Migration survival film");
                film.setInt(2, 2026);
                film.executeUpdate();
            }
            filmId = lastInsertId(connection);
            try (PreparedStatement screening = connection.prepareStatement(
                    "INSERT INTO screenings (film_id, venue, screening_time) VALUES (?, ?, ?)")) {
                screening.setLong(1, filmId);
                screening.setString(2, "Festival Cinema");
                screening.setString(3, "2026-12-15T19:30:00Z");
                screening.executeUpdate();
            }
            screeningId = lastInsertId(connection);
        }

        runner.applyPendingMigrations();

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement query = connection.prepareStatement(
                     "SELECT s.screening_room, s.venue, f.title "
                             + "FROM screenings s JOIN films f ON f.film_id = s.film_id "
                             + "WHERE s.screening_id = ?")) {
            query.setLong(1, screeningId);
            try (ResultSet resultSet = query.executeQuery()) {
                assertTrue(resultSet.next());
                assertEquals("Main Hall", resultSet.getString("screening_room"));
                assertEquals("Festival Cinema", resultSet.getString("venue"));
                assertEquals("Migration survival film", resultSet.getString("title"));
            }
        }
        assertEquals(5, countRows("schema_migrations"));
    }

    @Test
    void failedMigrationRollsBackSchemaAndDoesNotRecordItsVersion() throws Exception {
        ClassLoader classLoader = new ClassLoader(getClass().getClassLoader()) {
            @Override
            public java.io.InputStream getResourceAsStream(String name) {
                String content = switch (name) {
                    case "migrations/migration-list.txt" -> "001_create_test.sql\n";
                    case "migrations/001_create_test.sql" -> "CREATE TABLE transient_table (id INTEGER);"
                            + "INSERT INTO table_that_does_not_exist (id) VALUES (1);";
                    default -> null;
                };
                return content == null ? null
                        : new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
            }
        };
        MigrationRunner runner = new MigrationRunner(databaseManager, classLoader);

        assertThrows(SQLException.class, runner::applyPendingMigrations);
        assertFalse(tableExists("transient_table"));
        assertEquals(0, countRows("schema_migrations"));
    }

    @Test
    void rejectsUnorderedOrUnsafeMigrationNames() {
        MigrationRunner runner = new MigrationRunner(databaseManager);
        assertThrows(IllegalArgumentException.class,
                () -> runner.applyMigrations(List.of("../schema.sql")));
        assertThrows(IllegalArgumentException.class,
                () -> runner.applyMigrations(List.of("002_second.sql", "001_first.sql")));
    }

    private static long lastInsertId(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT last_insert_rowid()")) {
            assertTrue(resultSet.next());
            return resultSet.getLong(1);
        }
    }

    private int countRows(String table) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            assertTrue(resultSet.next());
            return resultSet.getInt(1);
        }
    }

    private boolean tableExists(String table) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM sqlite_schema WHERE type = 'table' AND name = ?")) {
            statement.setString(1, table);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private boolean columnExists(String table, String column) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (resultSet.next()) {
                if (column.equals(resultSet.getString("name"))) {
                    return true;
                }
            }
            return false;
        }
    }
}
