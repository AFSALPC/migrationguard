package io.github.afsalpc.migrationguard;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigInteger;
import java.sql.SQLException;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Script;
import io.github.afsalpc.migrationguard.model.ScriptResult;
import io.github.afsalpc.migrationguard.model.SqlFailure;
import io.github.afsalpc.migrationguard.model.ValidationReport;
import io.github.afsalpc.migrationguard.reporter.ReportFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

class ReportTest {
    @ParameterizedTest
    @CsvSource({
        "23502,NOT NULL", "23503,Foreign key", "23505,Unique", "23514,Check constraint",
        "42601,syntax", "42P01,Undefined table", "42703,Undefined column", "42P07,Duplicate table",
        "42701,Duplicate column", "22001,truncation", "22P02,Invalid text", "25P02,aborted",
        "57014,canceled", "25001,Active transaction", "42501,privilege", "ZZ999,PostgreSQL execution"
    })
    void explainsSqlStatesWithoutExposingValues(String state, String expected) {
        var failure = SqlFailure.from(new SQLException("sensitive value", state));
        assertThat(failure.message()).contains(expected);
        assertThat(failure.explanation()).isNotBlank();
        assertThat(failure.position()).isNull();
        assertThat(failure.toString()).doesNotContain("sensitive value");
    }

    private ValidationReport failureReport() {
        var error = new PSQLException(new ServerErrorMessage(
                "SERROR\0C23505\0Mprivate value\0Dprivate row\0temployees\0cid\0nemployees_pkey\0P21\0\0"));
        var first = new Script("V1__employees.sql", BigInteger.ONE, "private SQL");
        var next = new Script("V2__roles.sql", BigInteger.TWO, "private SQL");
        return new ValidationReport("16", 8, null,
                List.of(ScriptResult.failed(first, 7, error), ScriptResult.skipped(next)));
    }

    @Test
    void rendersReadablePlainText() throws Exception {
        assertThat(ReportFormat.CONSOLE.render(failureReport())).contains("[FAIL] V1__employees.sql",
                "SQLState: 23505", "Column: id", "Table: employees", "Constraint: employees_pkey",
                "Position: 21", "[SKIP]", "0 passed, 1 failed, 1 skipped", "Validation failed.")
                .doesNotContain("private", "\u001b");
    }

    @Test
    void serializesFlatErrorMetadataAndOmitsAbsentDetails() throws Exception {
        String json = ReportFormat.JSON.render(failureReport());
        var root = new ObjectMapper().readTree(json);
        assertThat(root.get("status").asText()).isEqualTo("FAILED");
        assertThat(root.get("database").asText()).isEqualTo("PostgreSQL");
        assertThat(root.get("total").asInt()).isEqualTo(2);
        assertThat(root.get("skipped").asInt()).isOne();
        assertThat(root.at("/migrations/0/sqlState").asText()).isEqualTo("23505");
        assertThat(root.at("/migrations/0/position").asInt()).isEqualTo(21);
        assertThat(root.at("/migrations/1/sqlState").isMissingNode()).isTrue();
        assertThat(json).doesNotContain("private", "baseline");
    }
}
