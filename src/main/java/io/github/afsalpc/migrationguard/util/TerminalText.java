package io.github.afsalpc.migrationguard.util;

public final class TerminalText {
    private TerminalText() {}

    public static String singleLine(Object value) {
        return String.valueOf(value).replaceAll("\\p{Cc}", "?");
    }
}
