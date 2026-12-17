package com.marquee.db;

import com.marquee.db.transactions.ConnectionProvider;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/** Applies ordered SQL migration resources once, recording each successful version. */
public final class MigrationRunner {
    private static final String MIGRATION_LIST_RESOURCE = "migrations/migration-list.txt";
    private static final Pattern MIGRATION_NAME = Pattern.compile("\\d{3}_[a-z0-9_]+\\.sql");

    private final ConnectionProvider connectionProvider;
    private final ClassLoader classLoader;

    public MigrationRunner(ConnectionProvider connectionProvider) {
        this(connectionProvider, MigrationRunner.class.getClassLoader());
    }

    MigrationRunner(ConnectionProvider connectionProvider, ClassLoader classLoader) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider, "connectionProvider");
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader");
    }

    /** Applies every migration not yet recorded in the database. Safe to call at startup. */
    public void applyPendingMigrations() throws SQLException, IOException {
        applyMigrations(loadMigrationList());
    }

    /** Package-private for integration tests that exercise a data-preserving upgrade. */
    void applyMigrations(List<String> migrationNames) throws SQLException, IOException {
        List<String> validatedNames = validateAndCopy(migrationNames);
        ensureHistoryTable();

        for (String migrationName : validatedNames) {
            if (!isApplied(migrationName)) {
                applyOne(migrationName, loadResource("migrations/" + migrationName));
            }
        }
    }

    private List<String> loadMigrationList() throws IOException {
        String content = loadResource(MIGRATION_LIST_RESOURCE);
        List<String> names = content.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
        return validateAndCopy(names);
    }

    private List<String> validateAndCopy(List<String> names) {
        Objects.requireNonNull(names, "migrationNames");
        List<String> validated = new ArrayList<>(names.size());
        String previous = null;
        for (String name : names) {
            if (name == null || !MIGRATION_NAME.matcher(name).matches()) {
                throw new IllegalArgumentException("Invalid migration resource name: " + name);
            }
            if (previous != null && previous.compareTo(name) >= 0) {
                throw new IllegalArgumentException("Migration names must be unique and ordered");
            }
            validated.add(name);
            previous = name;
        }
        return List.copyOf(validated);
    }

    private String loadResource(String resourceName) throws IOException {
        try (InputStream inputStream = classLoader.getResourceAsStream(resourceName)) {
            if (inputStream == null) {
                throw new IOException("Required migration resource was not found: " + resourceName);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void ensureHistoryTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS schema_migrations (
                    version     TEXT PRIMARY KEY,
                    applied_at  TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ', 'now'))
                )
                """;
        try (Connection connection = connectionProvider.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private boolean isApplied(String version) throws SQLException {
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM schema_migrations WHERE version = ?")) {
            statement.setString(1, version);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private void applyOne(String version, String script) throws SQLException {
        try (Connection connection = connectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                executeSqlScript(connection, script);
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO schema_migrations (version) VALUES (?)")) {
                    statement.setString(1, version);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException | Error exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    private void executeSqlScript(Connection connection, String script) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }
}
