package io.github.afsalpc.migrationguard.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.afsalpc.migrationguard.model.ScriptResult.Status;

public record ValidationReport(String postgresVersion, long durationMs, ScriptResult baseline,
                               List<ScriptResult> migrations) {
    public ValidationReport {
        migrations = List.copyOf(migrations);
    }

    @JsonProperty
    public String database() {
        return "PostgreSQL";
    }

    @JsonProperty
    public Status status() {
        return successful() ? Status.PASSED : Status.FAILED;
    }

    public boolean successful() {
        return (baseline == null || baseline.status() == Status.PASSED) && passed() == total();
    }

    @JsonProperty
    public int total() {
        return migrations.size();
    }

    @JsonProperty
    public long passed() {
        return count(Status.PASSED);
    }

    @JsonProperty
    public long failed() {
        return count(Status.FAILED);
    }

    @JsonProperty
    public long skipped() {
        return count(Status.SKIPPED);
    }

    private long count(Status status) {
        return migrations.stream().filter(result -> result.status() == status).count();
    }
}
