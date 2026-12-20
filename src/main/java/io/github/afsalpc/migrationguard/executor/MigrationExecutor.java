package io.github.afsalpc.migrationguard.executor;

import static io.github.afsalpc.migrationguard.util.TerminalText.singleLine;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import io.github.afsalpc.migrationguard.config.Settings;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Plan;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Script;
import io.github.afsalpc.migrationguard.model.ScriptResult;
import io.github.afsalpc.migrationguard.model.ValidationReport;
import io.github.afsalpc.migrationguard.model.ScriptResult.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MigrationExecutor {
    private static final Logger LOG = LoggerFactory.getLogger(MigrationExecutor.class);
    private final Connection connection;
    private final Settings settings;

    public MigrationExecutor(Connection connection, Settings settings) {
        this.connection = connection;
        this.settings = settings;
    }

    public ValidationReport validate(Plan plan) throws SQLException {
        long start = System.nanoTime();
        connection.setAutoCommit(false);
        ScriptResult baseline = plan.baseline() == null ? null : execute(plan.baseline());
        boolean stop = baseline != null && baseline.status() == Status.FAILED;
        var results = new ArrayList<ScriptResult>();
        for (Script script : plan.migrations()) {
            ScriptResult result = stop ? ScriptResult.skipped(script) : execute(script);
            results.add(result);
            if (settings.failFast() && result.status() == Status.FAILED) {
                stop = true;
            }
        }
        return new ValidationReport(settings.postgresVersion(), elapsed(start), baseline, results);
    }

    private ScriptResult execute(Script script) throws SQLException {
        if (settings.verbose()) {
            LOG.info("Applying {}", singleLine(script.file()));
        }
        long start = System.nanoTime();
        try {
            try (var statement = connection.createStatement()) {
                statement.setQueryTimeout(settings.timeout());
                statement.setEscapeProcessing(false);
                statement.execute("SET LOCAL standard_conforming_strings = on");
                statement.execute("SET LOCAL statement_timeout = " + settings.timeout() * 1000);
                // Send one complete script. PostgreSQL handles quotes, functions and statement boundaries.
                statement.execute(script.sql());
            }
            connection.commit();
            return ScriptResult.passed(script, elapsed(start));
        } catch (SQLException error) {
            String state = error.getSQLState();
            if (state == null || state.startsWith("08") || state.startsWith("57P0")
                    || state.startsWith("53") || state.startsWith("58")) {
                throw error;
            }
            try {
                connection.rollback();
            } catch (SQLException rollback) {
                error.addSuppressed(rollback);
                throw error;
            }
            return ScriptResult.failed(script, elapsed(start), error);
        }
    }

    private static long elapsed(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
