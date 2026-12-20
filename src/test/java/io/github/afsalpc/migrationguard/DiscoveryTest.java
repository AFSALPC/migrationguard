package io.github.afsalpc.migrationguard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Script;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DiscoveryTest {
    @TempDir Path directory;
    private final MigrationDiscovery discovery = new MigrationDiscovery();

    @Test
    void ordersNumericVersionsAndSnapshotsUtf8WithoutBom() throws Exception {
        for (String file : new String[]{"V10__third.sql", "V2__second.sql", "V001__first.sql",
                "V999999999999999999999__last.sql", "notes.txt"}) {
            Files.writeString(directory.resolve(file), "\uFEFFSELECT 'Zoë';");
        }
        var plan = discovery.discover(directory, null);
        assertThat(plan.baseline()).isNull();
        assertThat(plan.migrations()).extracting(Script::file).containsExactly(
                "V001__first.sql", "V2__second.sql", "V10__third.sql", "V999999999999999999999__last.sql");
        assertThat(plan.migrations().getFirst().sql()).isEqualTo("SELECT 'Zoë';");
        assertThat(plan.toString()).doesNotContain("Zoë");
    }

    @ParameterizedTest
    @ValueSource(strings = {"v1__x.sql", "V__x.sql", "V1_x.sql", "V1__.sql", "bad.SQL", "V1.1__x.sql"})
    void rejectsMalformedSqlEvenAlongsideValidFiles(String file) throws Exception {
        Files.writeString(directory.resolve("V2__ok.sql"), "SELECT 1");
        Files.writeString(directory.resolve(file), "SELECT 2");
        assertThatThrownBy(() -> discovery.discover(directory, null)).hasMessageContaining(file);
    }

    @Test
    void normalizesDuplicateVersions() throws Exception {
        Files.writeString(directory.resolve("V1__a.sql"), "SELECT 1");
        Files.writeString(directory.resolve("V001__b.sql"), "SELECT 2");
        assertThatThrownBy(() -> discovery.discover(directory, null))
                .hasMessageContainingAll("Duplicate version 1", "V1__a.sql", "V001__b.sql");
    }

    @Test
    void checksDirectoryAndBaselineBeforeDocker() throws Exception {
        Path missing = directory.resolve("missing");
        assertThatThrownBy(() -> discovery.discover(missing, null)).hasMessageContaining("readable");
        assertThatThrownBy(() -> discovery.discover(directory, null)).hasMessageContaining("No SQL");
        var file = Files.writeString(directory.resolve("V1__x.sql"), "SELECT 1");
        assertThatThrownBy(() -> discovery.discover(file, null)).hasMessageContaining("directory");
        assertThatThrownBy(() -> discovery.discover(directory, missing)).hasMessageContaining("readable SQL");
        assertThatThrownBy(() -> discovery.discover(directory, directory)).hasMessageContaining("readable SQL");
    }

    @Test
    void rejectsBaselineThatWouldRunTwice() throws Exception {
        var file = Files.writeString(directory.resolve("V1__schema.sql"), "SELECT 1;");
        assertThatThrownBy(() -> discovery.discover(directory, file.toAbsolutePath()))
                .hasMessageContaining("Baseline is also a migration");
    }

    @ParameterizedTest
    @ValueSource(strings = {"BEGIN WORK", "START /* nested /* text */ */ TRANSACTION", "coMMit",
            "end work", "ROLLBACK TO s", "ABORT", "SAVEPOINT s", "RELEASE SAVEPOINT s",
            "PREPARE -- comment\n TRANSACTION 'x'", "COMMIT AND CHAIN"})
    void rejectsTransactionControlAfterOtherStatements(String command) throws Exception {
        var file = directory.resolve("V1__control.sql");
        Files.writeString(file, "SELECT 'private'; -- ignore\n /* test */ " + command + "; SELECT 2;");
        assertThatThrownBy(() -> discovery.discover(directory, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContainingAll("transaction control", "V1__control.sql")
                .hasMessageNotContaining("private");
    }

    @Test
    void preservesQuotedTextAndSqlFunctionBodies() throws Exception {
        String sql = """
                -- BEGIN; END;
                /* COMMIT; /* ROLLBACK; */ */
                SELECT 'it''s; COMMIT;', E'a\\'; ROLLBACK;', 1 AS "a; END;";
                DO $tag$ BEGIN PERFORM 'x; COMMIT;'; END $tag$;
                CREATE FUNCTION inc(i int) RETURNS int LANGUAGE SQL
                  BEGIN ATOMIC SELECT i + 1; END;
                PREPARE increment(int) AS SELECT inc($1);
                """;
        var file = Files.writeString(directory.resolve("V2__function.sql"), sql);
        assertThat(discovery.discover(directory, null).migrations().getFirst().sql()).isEqualTo(sql);
        Files.writeString(file, sql + " COMMIT;");
        assertThatThrownBy(() -> discovery.discover(directory, null)).hasMessageContaining("transaction control");
    }

    @Test
    void identifierPairCannotHideTransactionEnd() throws Exception {
        Files.writeString(directory.resolve("V1__alias.sql"), "SELECT begin atomic FROM t; END;");
        assertThatThrownBy(() -> discovery.discover(directory, null)).hasMessageContaining("transaction control");
    }

    @Test
    void rejectsInvalidEncoding() throws Exception {
        Files.write(directory.resolve("V1__x.sql"), new byte[]{(byte) 0xFF});
        assertThatThrownBy(() -> discovery.discover(directory, null)).hasMessageContaining("UTF-8");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t\n", "\uFEFF ", "SELECT 1\0"})
    void rejectsEmptyOrUnsafeFiles(String contents) throws Exception {
        Files.writeString(directory.resolve("V1__x.sql"), contents);
        assertThatThrownBy(() -> discovery.discover(directory, null)).hasMessageContaining("Empty SQL");
    }
}
