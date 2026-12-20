package io.github.afsalpc.migrationguard.discovery;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

import org.postgresql.core.Parser;

/** Inspect statement leaders only. PostgreSQL still executes the original, unmodified script. */
final class TransactionPolicy {
    private static final Set<String> CONTROL = Set.of(
            "BEGIN", "COMMIT", "END", "ROLLBACK", "ABORT", "SAVEPOINT", "RELEASE");

    private TransactionPolicy() {}

    static void check(Path file, String sql) {
        char[] chars = sql.toCharArray();
        boolean first = true;
        boolean createStatement = false;
        boolean routine = false;
        boolean atomicBody = false;
        boolean transactionPrefix = false;
        String previous = "";
        for (int i = 0; i < chars.length; i++) {
            char ch = chars[i];
            if (Character.isWhitespace(ch)) {
                continue;
            }
            if (ch == '-' || ch == '/') {
                int last = ch == '-' ? Parser.parseLineComment(chars, i) : Parser.parseBlockComment(chars, i);
                if (last > i) {
                    i = last;
                    continue;
                }
            }
            if (ch == ';') {
                createStatement = false;
                routine = false;
                first = true;
                transactionPrefix = false;
                previous = "";
                continue;
            }

            String word = "";
            if (Parser.isIdentifierStartChar(ch) && ch != '$') {
                int start = i;
                while (i + 1 < chars.length && Parser.isIdentifierContChar(chars[i + 1])) {
                    i++;
                }
                word = sql.substring(start, i + 1).toUpperCase(Locale.ROOT);
            } else {
                i = switch (ch) {
                    case '\'' -> Parser.parseSingleQuotes(chars, i, true);
                    case '"' -> Parser.parseDoubleQuotes(chars, i);
                    case '$' -> Parser.parseDollarQuotes(chars, i);
                    default -> i;
                };
            }

            // SQL-language routines may have an unquoted BEGIN ATOMIC ... ; END body.
            if (first) {
                createStatement = word.equals("CREATE");
            }
            if (createStatement && (previous.equals("CREATE") || previous.equals("REPLACE"))) {
                routine = word.equals("FUNCTION") || word.equals("PROCEDURE");
            }
            if (routine && previous.equals("BEGIN") && word.equals("ATOMIC")) {
                atomicBody = true;
            }
            if (first && atomicBody && word.equals("END")) {
                atomicBody = false;
            } else if ((first && CONTROL.contains(word)) || (transactionPrefix && word.equals("TRANSACTION"))) {
                throw new IllegalArgumentException("Explicit transaction control in " + file
                        + ". Remove transaction commands so MigrationGuard can roll back the file.");
            }
            transactionPrefix = first && (word.equals("START") || word.equals("PREPARE"));
            previous = word;
            first = false;
        }
    }
}
