package io.github.afsalpc.migrationguard.container;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Properties;
import java.util.UUID;

import io.github.afsalpc.migrationguard.config.Settings;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.TestcontainersConfiguration;

public final class DisposablePostgres implements AutoCloseable {
    private final PostgreSQLContainer container;
    private final int timeout;

    public DisposablePostgres(Settings settings) {
        timeout = settings.timeout();
        container = new PostgreSQLContainer("postgres:" + settings.postgresVersion() + "-alpine")
                .withDatabaseName("validation")
                .withUsername("bootstrap_" + UUID.randomUUID().toString().replace("-", ""))
                .withPassword(UUID.randomUUID().toString())
                .withStartupAttempts(1)
                .withStartupTimeout(Duration.ofSeconds(timeout));
    }

    public Connection start() throws SQLException {
        if (TestcontainersConfiguration.getInstance().isRyukPrivileged()) {
            throw new InfrastructureException("Disable privileged Ryuk in your Testcontainers configuration.", null);
        }
        try {
            container.start();
        } catch (RuntimeException error) {
            throw new InfrastructureException("Cannot start PostgreSQL. Check the Docker daemon, Linux container "
                    + "mode, image access and --timeout (" + error.getClass().getSimpleName() + ").", error);
        }

        // Only generated UUIDs enter the DDL. Close the administrator session before executing user SQL.
        String password = UUID.randomUUID().toString();
        try (var admin = connect(container.getUsername(), container.getPassword());
             var statement = admin.createStatement()) {
            statement.execute("CREATE ROLE migrator LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE "
                    + "NOREPLICATION NOBYPASSRLS PASSWORD '" + password + "'");
            statement.execute("GRANT USAGE, CREATE ON SCHEMA public TO migrator");
        }
        return connect("migrator", password);
    }

    private Connection connect(String user, String password) throws SQLException {
        var properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("connectTimeout", Integer.toString(timeout));
        properties.setProperty("socketTimeout", Integer.toString(timeout + 10));
        properties.setProperty("preferQueryMode", "simple");
        return DriverManager.getConnection(container.getJdbcUrl(), properties);
    }

    String containerId() {
        return container.getContainerId();
    }

    @Override
    public void close() {
        try {
            container.stop();
        } catch (RuntimeException error) {
            throw new InfrastructureException("Docker could not remove the PostgreSQL container.", error);
        }
    }

    public static final class InfrastructureException extends RuntimeException {
        InfrastructureException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
