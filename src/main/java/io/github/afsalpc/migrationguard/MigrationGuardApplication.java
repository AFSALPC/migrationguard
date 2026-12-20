package io.github.afsalpc.migrationguard;

import java.util.concurrent.Callable;

import io.github.afsalpc.migrationguard.cli.ExitCode;
import io.github.afsalpc.migrationguard.cli.ValidateCommand;
import io.github.afsalpc.migrationguard.cli.Version;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;

@Command(name = "migrationguard", mixinStandardHelpOptions = true, versionProvider = Version.class,
        description = "Test SQL migrations in a disposable PostgreSQL container.",
        subcommands = ValidateCommand.class)
public final class MigrationGuardApplication implements Callable<Integer> {
    @Spec private CommandSpec spec;

    public static void main(String[] args) {
        System.exit(commandLine().execute(args));
    }

    public static CommandLine commandLine() {
        return new CommandLine(new MigrationGuardApplication())
                .setCaseInsensitiveEnumValuesAllowed(true)
                .setExpandAtFiles(false)
                .setExecutionExceptionHandler((error, command, parsed) -> {
                    command.getErr().println("Unexpected internal failure (" + error.getClass().getSimpleName()
                            + "). Please report the steps to reproduce.");
                    return ExitCode.INTERNAL;
                });
    }

    @Override
    public Integer call() {
        spec.commandLine().usage(spec.commandLine().getErr());
        return ExitCode.CONFIGURATION;
    }
}
