package io.github.afsalpc.migrationguard;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.afsalpc.migrationguard.config.Settings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class CliTest {
    private final StringWriter stdout = new StringWriter();
    private final StringWriter stderr = new StringWriter();
    private final CommandLine cli = MigrationGuardApplication.commandLine()
            .setOut(new PrintWriter(stdout, true)).setErr(new PrintWriter(stderr, true));

    @Test
    void displaysHelpAndVersionWithoutDocker() {
        assertThat(cli.execute("--help")).isZero();
        assertThat(cli.execute("validate", "--help")).isZero();
        assertThat(cli.execute("--version")).isZero();
        assertThat(stdout.toString()).contains("MigrationGuard v", "--migrations", "--fail-fast")
                .doesNotContain("${project.version}");
        assertThat(stderr.toString()).isEmpty();
    }

    @Test
    void rejectsMissingDirectoryAndUnknownFlags() {
        assertThat(cli.execute()).isEqualTo(2);
        assertThat(cli.execute("validate")).isEqualTo(2);
        assertThat(cli.execute("validate", "--migrations", "missing/path")).isEqualTo(2);
        assertThat(stderr.toString()).contains("readable migration directory");
        assertThat(cli.execute("validate", "--migrations", ".", "--unknown")).isEqualTo(2);
        assertThat(cli.execute("validate", "--migrations", ".", "--format", "xml")).isEqualTo(2);
        assertThat(stderr.toString()).contains("--migrations", "--unknown", "xml");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "3601", "one"})
    void rejectsInvalidTimeout(String timeout) {
        assertThat(cli.execute("validate", "--migrations", ".", "--timeout", timeout)).isEqualTo(2);
        assertThat(stderr.toString()).contains("--timeout");
    }

    @ParameterizedTest
    @ValueSource(strings = {"latest", "postgres:16", "16.2", "16-alpine", "../image", "999"})
    void restrictsImageSelection(String version) {
        assertThat(cli.execute("validate", "--migrations", ".", "--postgres-version", version)).isEqualTo(2);
        assertThat(stderr.toString()).contains("--postgres-version");
    }

    @Test
    void protectsExistingOutputAndRejectsMissingParent(@TempDir Path tmp) throws Exception {
        var output = Files.writeString(tmp.resolve("schema.sql"), "SELECT 1");
        for (Path path : new Path[]{output, tmp, tmp.resolve("missing/report.json")}) {
            assertThat(cli.execute("validate", "--migrations", ".", "--output", path.toString())).isEqualTo(2);
        }
        Settings.checkOutput(tmp.resolve("new.json"));
        assertThat(stderr.toString()).contains("--output");
        assertThat(Files.readString(output)).isEqualTo("SELECT 1");
    }

    @Test
    void rejectsTransactionControlInBaselineBeforeStartingDocker(@TempDir Path tmp) throws Exception {
        var baseline = Files.writeString(tmp.resolve("baseline.sql"), "BEGIN; SELECT 1; COMMIT;");
        int code = cli.execute("validate", "--baseline", baseline.toString(),
                "--migrations", "examples/valid-migrations", "--format", "json", "--verbose");
        assertThat(code).isEqualTo(2);
        assertThat(stdout.toString()).isEmpty();
        assertThat(stderr.toString()).contains("baseline.sql", "transaction control");
    }

    @Test
    void sanitizesUnexpectedFailure() {
        @CommandLine.Command(name = "broken")
        class BrokenCommand implements Runnable {
            @Override
            public void run() {
                throw new IllegalStateException("private data");
            }
        }
        cli.addSubcommand(new BrokenCommand()).setErr(new PrintWriter(stderr, true));
        assertThat(cli.execute("broken")).isEqualTo(4);
        assertThat(stderr.toString()).contains("internal failure").doesNotContain("private data");
    }
}
