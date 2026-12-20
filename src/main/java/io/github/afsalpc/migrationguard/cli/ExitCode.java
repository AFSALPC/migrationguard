package io.github.afsalpc.migrationguard.cli;

public final class ExitCode {
    public static final int SUCCESS = 0;
    public static final int SQL_FAILURE = 1;
    public static final int CONFIGURATION = 2;
    public static final int INFRASTRUCTURE = 3;
    public static final int INTERNAL = 4;

    private ExitCode() {}
}
