package io.github.afsalpc.migrationguard.model;

import java.math.BigInteger;
import java.sql.SQLException;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Script;

public record ScriptResult(String file, BigInteger version, Status status, long durationMs,
                           @JsonUnwrapped SqlFailure failure) {
    public enum Status { PASSED, FAILED, SKIPPED }

    public static ScriptResult skipped(Script script) {
        return new ScriptResult(script.file(), script.version(), Status.SKIPPED, 0, null);
    }

    public static ScriptResult passed(Script script, long durationMs) {
        return new ScriptResult(script.file(), script.version(), Status.PASSED, durationMs, null);
    }

    public static ScriptResult failed(Script script, long durationMs, SQLException error) {
        return new ScriptResult(script.file(), script.version(), Status.FAILED, durationMs, SqlFailure.from(error));
    }
}
