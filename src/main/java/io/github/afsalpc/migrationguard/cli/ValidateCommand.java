package io.github.afsalpc.migrationguard.cli;

import static io.github.afsalpc.migrationguard.util.TerminalText.singleLine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.SQLException;
import java.util.concurrent.Callable;

import io.github.afsalpc.migrationguard.config.Settings;
import io.github.afsalpc.migrationguard.container.DisposablePostgres;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery;
import io.github.afsalpc.migrationguard.executor.MigrationExecutor;
import io.github.afsalpc.migrationguard.model.ValidationReport;
import io.github.afsalpc.migrationguard.reporter.ReportFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

@Command(name = "validate", mixinStandardHelpOptions = true, versionProvider = Version.class,
        description = "Apply trusted UTF-8 SQL files in numeric order. Requires Docker.")
public final class ValidateCommand implements Callable<Integer> {
    private static final Logger LOG = LoggerFactory.getLogger(ValidateCommand.class);

    @Spec private CommandSpec spec;

    @Option(names = "--migrations", required = true, paramLabel = "DIR",
            description = "Directory of V<number>__<name>.sql files.")
    private Path migrations;

    @Option(names = "--baseline", paramLabel = "FILE", description = "Initialize the database with this SQL file.")
    private Path baseline;

    @Option(names = "--postgres-version", defaultValue = "16", description = "PostgreSQL major: 15, 16 (default), 17, 18.")
    private String postgresVersion;

    @Option(names = "--timeout", defaultValue = "60", description = "Readiness and per-file timeout in seconds (1-3600, default 60).")
    private int timeout;

    @Option(names = "--format", defaultValue = "console", description = "Report format: console (default) or json.")
    private ReportFormat format;

    @Option(names = "--output", paramLabel = "FILE", description = "Write the report to a new file instead of stdout.")
    private Path output;

    @Option(names = "--fail-fast", description = "Skip remaining migrations after the first SQL error.")
    private boolean failFast;

    @Option(names = "--verbose", description = "Show progress on stderr without SQL text.")
    private boolean verbose;

    @Override
    public Integer call() throws IOException {
        Settings settings;
        MigrationDiscovery.Plan plan;
        try {
            settings = new Settings(postgresVersion, timeout, failFast, verbose);
            Settings.checkOutput(output);
            plan = new MigrationDiscovery().discover(migrations, baseline);
        } catch (IllegalArgumentException | IOException error) {
            spec.commandLine().getErr().println("Invalid input: "
                    + singleLine(error.getMessage()));
            return ExitCode.CONFIGURATION;
        }

        if (verbose) {
            LOG.info("Found {} migration(s). Starting PostgreSQL {}...", plan.migrations().size(), postgresVersion);
        }
        ValidationReport report;
        try (var database = new DisposablePostgres(settings);
             var connection = database.start()) {
            report = new MigrationExecutor(connection, settings).validate(plan);
        } catch (DisposablePostgres.InfrastructureException error) {
            spec.commandLine().getErr().println(error.getMessage());
            return ExitCode.INFRASTRUCTURE;
        } catch (SQLException error) {
            spec.commandLine().getErr().println("Database connection or transaction recovery failed (SQLState "
                    + error.getSQLState() + "). Check Docker connectivity and --timeout.");
            return ExitCode.INFRASTRUCTURE;
        }
        String rendered = format.render(report);
        if (output == null) {
            var out = spec.commandLine().getOut();
            out.println(rendered);
            if (out.checkError()) {
                spec.commandLine().getErr().println("Cannot write report to stdout.");
                return ExitCode.CONFIGURATION;
            }
        } else {
            try {
                Files.writeString(output, rendered + System.lineSeparator(), StandardOpenOption.CREATE_NEW);
            } catch (IOException error) {
                spec.commandLine().getErr().println("Cannot write report: " + singleLine(output));
                return ExitCode.CONFIGURATION;
            }
        }
        return report.successful() ? ExitCode.SUCCESS : ExitCode.SQL_FAILURE;
    }
}
