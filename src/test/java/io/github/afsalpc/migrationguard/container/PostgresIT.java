package io.github.afsalpc.migrationguard.container;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.afsalpc.migrationguard.MigrationGuardApplication;
import io.github.afsalpc.migrationguard.config.Settings;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Plan;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Script;
import io.github.afsalpc.migrationguard.executor.MigrationExecutor;
import io.github.afsalpc.migrationguard.model.ScriptResult.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.DockerClientFactory;

class PostgresIT {
    private static final String BASELINE = "examples/baseline/schema.sql";
    private static final String VALID = "examples/valid-migrations";
    private static final String INVALID = "examples/invalid-migrations/";
    private final Settings settings = new Settings(System.getProperty("test.postgres.major", "16"), 60, false, false);
    private final MigrationDiscovery discovery = new MigrationDiscovery();

    @Test
    void validatesExamplesOnRestrictedConnectionAndRemovesContainer() throws Exception {
        String id;
        try (var database = new DisposablePostgres(settings);
             var connection = database.start();
             var statement = connection.createStatement()) {
            id = database.containerId();
            var docker = DockerClientFactory.instance().client();
            var host = docker.inspectContainerCmd(id).exec().getHostConfig();
            assertThat(host.getPrivileged()).isFalse();
            assertThat(host.getBinds()).isNullOrEmpty();
            try (var rows = statement.executeQuery("SELECT current_user, rolsuper, rolcreatedb, rolcreaterole "
                    + "FROM pg_roles WHERE rolname = current_user")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("migrator");
                assertThat(rows.getBoolean(2) || rows.getBoolean(3) || rows.getBoolean(4)).isFalse();
            }

            try (var version = statement.executeQuery("SHOW server_version")) {
                assertThat(version.next()).isTrue();
                String actual = version.getString(1);
                assertThat(actual).startsWith(settings.postgresVersion() + ".");
                System.out.println("PostgreSQL server " + actual);
            }

            var executor = new MigrationExecutor(connection, settings);
            var plan = discovery.discover(Path.of(VALID), Path.of(BASELINE));
            var success = executor.validate(plan);
            assertThat(success.baseline().status()).isEqualTo(Status.PASSED);
            assertThat(success.passed()).isEqualTo(3);
            try (var rows = statement.executeQuery("SELECT employee_label(2)")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("Zoë Lane; zoe@example.org");
            }

            // Each example fails in its first file. Rollback keeps the common schema usable.
            var errors = Map.of(
                    "not-null", "23502",
                    "check-constraint", "23514",
                    "duplicate-key", "23505",
                    "foreign-key", "23503",
                    "syntax", "42601",
                    "missing-table", "42P01",
                    "missing-column", "42703",
                    "duplicate-column", "42701",
                    "invalid-type", "22P02",
                    "rollback", "23502");
            for (var scenario : errors.entrySet()) {
                var invalid = discovery.discover(Path.of(INVALID + scenario.getKey()), null);
                var report = executor.validate(invalid);
                assertThat(report.failed()).as(scenario.getKey()).isOne();
                assertThat(report.migrations().getFirst().failure().sqlState())
                        .as(scenario.getKey()).isEqualTo(scenario.getValue());
                if (scenario.getKey().equals("check-constraint")) {
                    assertThat(report.migrations().getFirst().failure().constraint())
                            .isEqualTo("employees_hours_per_week_check");
                }
                if (scenario.getKey().equals("rollback")) {
                    assertThat(report.passed()).isOne();
                }
            }
        }
        try (var list = DockerClientFactory.instance().client().listContainersCmd().withShowAll(true)) {
            assertThat(list.exec()).noneMatch(container -> id.equals(container.getId()));
        }
    }

    @Test
    void deferredFailureRollsBackEveryChangeAndPreservesPriorCommits(@TempDir Path folder) throws Exception {
        Files.writeString(folder.resolve("V1__init.sql"), """
                CREATE TABLE parent (id int PRIMARY KEY);
                CREATE TABLE child (id int REFERENCES parent DEFERRABLE INITIALLY DEFERRED);
                INSERT INTO parent VALUES (1);
                """);
        Files.writeString(folder.resolve("V2__invalid.sql"),
                "INSERT INTO parent VALUES (2); INSERT INTO child VALUES (3);");
        Files.writeString(folder.resolve("V10__retry.sql"),
                "INSERT INTO parent VALUES (2); INSERT INTO child VALUES (1);");
        try (var database = new DisposablePostgres(settings);
             var connection = database.start()) {
            var result = new MigrationExecutor(connection, settings).validate(discovery.discover(folder, null));
            assertThat(result.migrations()).extracting(row -> row.status())
                    .containsExactly(Status.PASSED, Status.FAILED, Status.PASSED);
            assertThat(result.migrations().get(1).failure().sqlState()).isEqualTo("23503");
            try (var statement = connection.createStatement();
                 var rows = statement.executeQuery("SELECT id FROM child")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getInt(1)).isOne();
                assertThat(rows.next()).isFalse();
            }
        }
    }

    @Test
    void emptyDatabaseTimeoutAndRecovery() throws Exception {
        try (var database = new DisposablePostgres(settings);
             var connection = database.start()) {
            var executor = new MigrationExecutor(connection, new Settings(settings.postgresVersion(), 1, false, false));
            var result = executor.validate(new Plan(null, List.of(
                    new Script("V1__wait.sql", BigInteger.ONE, "SELECT pg_sleep(5);"),
                    new Script("V2__ok.sql", BigInteger.TWO, "CREATE TABLE recovered (id int);"))));
            assertThat(result.migrations().getFirst().failure().sqlState()).isEqualTo("57014");
            assertThat(result.passed()).isOne();
        }
    }

    @Test
    void rejectsNonTransactionalSqlAndRedactsServerExceptions() throws Exception {
        try (var database = new DisposablePostgres(settings);
             var connection = database.start()) {
            var executor = new MigrationExecutor(connection, settings);
            var report = executor.validate(new Plan(null, List.of(
                    new Script("V1__table.sql", BigInteger.ONE, "CREATE TABLE sample (id int);"),
                    new Script("V2__index.sql", BigInteger.TWO, "CREATE INDEX CONCURRENTLY idx ON sample (id);"),
                    new Script("V3__raise.sql", BigInteger.valueOf(3),
                            "DO $$ BEGIN RAISE EXCEPTION 'private value'; END $$;"))));
            assertThat(report.passed()).isOne();
            assertThat(report.migrations().get(1).failure().sqlState()).isEqualTo("25001");
            assertThat(report.migrations().getLast().failure().sqlState()).isEqualTo("P0001");
            assertThat(report.toString()).doesNotContain("private value");
        }
    }

    @Test
    void cliProducesJsonFileAndSuccessExit(@TempDir Path tmp) throws Exception {
        Path output = tmp.resolve("result.json");
        var out = new StringWriter();
        int code = MigrationGuardApplication.commandLine().setOut(new PrintWriter(out, true))
                .execute("validate", "--baseline", BASELINE, "--migrations", Path.of(VALID).toAbsolutePath().toString(),
                        "--postgres-version", settings.postgresVersion(), "--format", "json", "--verbose", "--output", output.toString());
        assertThat(code).isZero();
        assertThat(out.toString()).isEmpty();
        var report = new ObjectMapper().readTree(Files.readString(output));
        assertThat(report.get("status").asText()).isEqualTo("PASSED");
        assertThat(report.get("passed").asInt()).isEqualTo(3);
    }

    @Test
    void cliStopsOnFirstFailureAndKeepsJsonClean() throws Exception {
        var out = new StringWriter();
        int code = MigrationGuardApplication.commandLine().setOut(new PrintWriter(out, true))
                .execute("validate", "--baseline", BASELINE, "--migrations", INVALID + "rollback",
                        "--postgres-version", settings.postgresVersion(), "--format", "json", "--fail-fast");
        assertThat(code).isOne();
        var report = new ObjectMapper().readTree(out.toString());
        assertThat(report.get("status").asText()).isEqualTo("FAILED");
        assertThat(report.get("skipped").asInt()).isOne();
        assertThat(report.at("/migrations/0/sqlState").asText()).isEqualTo("23502");
        assertThat(report.at("/migrations/0/message").asText()).contains("null value in column");
        assertThat(report.at("/migrations/0/table").asText()).isEqualTo("employees");
        assertThat(report.at("/migrations/0/column").asText()).isEqualTo("name");
    }

    @Test
    void brokenBaselineSkipsEveryMigration(@TempDir Path tmp) throws Exception {
        var baseline = Files.writeString(tmp.resolve("bad.sql"), "SELECT * FROM nonexistent_table;");
        var out = new StringWriter();
        int code = MigrationGuardApplication.commandLine().setOut(new PrintWriter(out, true))
                .execute("validate", "--baseline", baseline.toString(), "--migrations", VALID,
                        "--postgres-version", settings.postgresVersion());
        assertThat(code).isOne();
        assertThat(out.toString()).contains("Baseline", "[FAIL] bad.sql", "42P01", "0 failed, 3 skipped");
    }
}
