package io.github.afsalpc.migrationguard.reporter;

import static io.github.afsalpc.migrationguard.util.TerminalText.singleLine;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import io.github.afsalpc.migrationguard.cli.Version;
import io.github.afsalpc.migrationguard.model.ScriptResult;
import io.github.afsalpc.migrationguard.model.ValidationReport;

public enum ReportFormat {
    CONSOLE, JSON;

    public String render(ValidationReport report) throws JsonProcessingException {
        if (this == JSON) {
            return JsonMapper.builder().defaultPropertyInclusion(
                            JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.ALWAYS)).build()
                    .writerWithDefaultPrettyPrinter().writeValueAsString(report);
        }
        var out = new StringBuilder(Version.NAME).append("\nDatabase: PostgreSQL ")
                .append(report.postgresVersion()).append("\n\n");
        if (report.baseline() != null) {
            out.append("Baseline\n");
            append(out, report.baseline());
        }
        out.append("Migrations\n");
        report.migrations().forEach(result -> append(out, result));
        out.append("\nSummary: ").append(report.total()).append(" total, ").append(report.passed())
                .append(" passed, ").append(report.failed()).append(" failed, ").append(report.skipped())
                .append(" skipped (").append(report.durationMs()).append(" ms)\n");
        return out.append(report.successful() ? "Validation passed." : "Validation failed.").toString();
    }

    private static void append(StringBuilder out, ScriptResult result) {
        String label = switch (result.status()) {
            case PASSED -> "PASS";
            case FAILED -> "FAIL";
            case SKIPPED -> "SKIP";
        };
        out.append('[').append(label).append("] ").append(singleLine(result.file()))
                .append(" (").append(result.durationMs()).append(" ms)\n");
        var failure = result.failure();
        if (failure != null) {
            field(out, "SQLState", failure.sqlState());
            field(out, "Message", failure.message());
            field(out, "Table", failure.table());
            field(out, "Column", failure.column());
            field(out, "Constraint", failure.constraint());
            field(out, "Position", failure.position());
            field(out, "Suggestion", failure.explanation());
        }
    }

    private static void field(StringBuilder out, String label, Object value) {
        if (value != null) {
            out.append("  ").append(label).append(": ").append(singleLine(value)).append('\n');
        }
    }
}
