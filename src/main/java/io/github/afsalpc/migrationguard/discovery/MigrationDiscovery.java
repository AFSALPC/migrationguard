package io.github.afsalpc.migrationguard.discovery;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.MalformedInputException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.regex.Pattern;

public final class MigrationDiscovery {
    private static final Pattern NAME = Pattern.compile("V([0-9]+)__[A-Za-z0-9][A-Za-z0-9_-]*\\.sql");

    public record Script(String file, BigInteger version, String sql) {
        @Override
        public String toString() {
            return file;
        }
    }

    public record Plan(Script baseline, List<Script> migrations) {
        public Plan {
            migrations = List.copyOf(migrations);
        }
    }

    public Plan discover(Path directory, Path baseline) throws IOException {
        if (directory.toString().isBlank() || !Files.isDirectory(directory) || !Files.isReadable(directory)) {
            throw new IllegalArgumentException("Expected a readable migration directory: " + directory);
        }
        Script initial = baseline == null ? null : read(baseline, null);
        var scripts = new TreeMap<BigInteger, Script>();
        try (var entries = Files.newDirectoryStream(directory)) {
            for (Path entry : entries) {
                String file = entry.getFileName().toString();
                if (!file.toLowerCase(Locale.ROOT).endsWith(".sql")) {
                    continue;
                }
                var match = NAME.matcher(file);
                if (!match.matches()) {
                    throw new IllegalArgumentException("Expected V<number>__<name>.sql: " + file);
                }
                if (baseline != null && Files.isSameFile(entry, baseline)) {
                    throw new IllegalArgumentException("Baseline is also a migration: " + file
                            + ". Keep the baseline outside the migration directory.");
                }
                var version = new BigInteger(match.group(1));
                Script previous = scripts.putIfAbsent(version, read(entry, version));
                if (previous != null) {
                    throw new IllegalArgumentException("Duplicate version " + version + ": "
                            + previous.file() + " and " + file);
                }
            }
        } catch (DirectoryIteratorException error) {
            throw error.getCause();
        }
        if (scripts.isEmpty()) {
            throw new IllegalArgumentException("No SQL migrations found in " + directory);
        }
        return new Plan(initial, List.copyOf(scripts.values()));
    }

    private Script read(Path file, BigInteger version) throws IOException {
        if (Files.isSymbolicLink(file)) {
            throw new IllegalArgumentException("Supply a regular SQL file instead of a symbolic link: " + file);
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || !Files.isReadable(file)) {
            throw new IllegalArgumentException("Expected a readable SQL file: " + file);
        }
        String sql;
        try {
            sql = Files.readString(file);
        } catch (MalformedInputException error) {
            throw new IllegalArgumentException("Expected UTF-8 SQL: " + file, error);
        }
        if (sql.startsWith("\uFEFF")) {
            sql = sql.substring(1);
        }
        if (sql.isBlank() || sql.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Empty SQL or embedded NUL: " + file);
        }
        TransactionPolicy.check(file, sql);
        return new Script(file.getFileName().toString(), version, sql);
    }
}
