package io.github.afsalpc.migrationguard.config;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Set;

public record Settings(String postgresVersion, int timeout, boolean failFast, boolean verbose) {
    private static final Set<String> SUPPORTED = Set.of("15", "16", "17", "18");

    public Settings {
        if (!SUPPORTED.contains(postgresVersion)) {
            throw new IllegalArgumentException("--postgres-version must be 15, 16, 17 or 18.");
        }
        if (timeout < 1 || timeout > 3600) {
            throw new IllegalArgumentException("--timeout must be between 1 and 3600 seconds.");
        }
    }

    public static void checkOutput(Path output) {
        if (output == null) {
            return;
        }
        Path parent = output.toAbsolutePath().getParent();
        if (Files.exists(output, LinkOption.NOFOLLOW_LINKS) || parent == null
                || !Files.isDirectory(parent) || !Files.isWritable(parent)) {
            throw new IllegalArgumentException("--output requires a new file in a writable directory: " + output);
        }
    }
}
