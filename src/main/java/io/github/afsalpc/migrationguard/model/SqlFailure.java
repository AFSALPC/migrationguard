package io.github.afsalpc.migrationguard.model;

import java.sql.SQLException;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

public record SqlFailure(String sqlState, String message, String explanation, String table,
                         String column, String constraint, Integer position) {

    public static SqlFailure from(SQLException error) {
        ServerErrorMessage detail = error instanceof PSQLException pg ? pg.getServerErrorMessage() : null;
        String state = error.getSQLState();
        Advice advice = classify(state);
        // DETAIL, HINT, CONTEXT and arbitrary primary messages can disclose row data or RAISE text.
        String message = detail == null ? advice.message() : safeMessage(detail.getMessage(), advice.message());
        return new SqlFailure(state, message, advice.explanation(),
                detail == null ? null : detail.getTable(),
                detail == null ? null : detail.getColumn(),
                detail == null ? null : detail.getConstraint(),
                detail == null || detail.getPosition() <= 0 ? null : detail.getPosition());
    }

    private static String safeMessage(String message, String fallback) {
        // Retain standard server messages with simple identifiers. Never echo literals or arbitrary text.
        if (message != null && message.matches(
                "null value in column \"\\w+\" of relation \"\\w+\" violates not-null constraint"
                + "|duplicate key value violates unique constraint \"\\w+\""
                + "|insert or update on table \"\\w+\" violates foreign key constraint \"\\w+\""
                + "|new row for relation \"\\w+\" violates check constraint \"\\w+\""
                + "|(?:column|relation) \"\\w+\" (?:does not exist|already exists)"
                + "|column \"\\w+\" of relation \"\\w+\" already exists"
                + "|value too long for type character varying\\(\\d+\\)"
                + "|canceling statement due to statement timeout")) {
            return message;
        }
        return fallback;
    }

    private record Advice(String message, String explanation) {}

    private static Advice classify(String state) {
        return switch (state) {
            case "23502" -> new Advice("NOT NULL violation", "Supply a value or define a suitable default.");
            case "23503" -> new Advice("Foreign key violation", "Check the referenced key and the order of changes.");
            case "23505" -> new Advice("Unique constraint violation", "Check duplicate values and sequence state.");
            case "23514" -> new Advice("Check constraint violation", "Compare the row with its CHECK expression.");
            case "42601" -> new Advice("SQL syntax error", "Review SQL near the reported position, if present.");
            case "42P01" -> new Advice("Undefined table", "Check schema, search path and migration order.");
            case "42703" -> new Advice("Undefined column", "Check column names and earlier ALTER statements.");
            case "42P07" -> new Advice("Duplicate table", "Check for an existing relation of the same name.");
            case "42701" -> new Advice("Duplicate column", "Check the baseline and earlier column additions.");
            case "22001" -> new Advice("String data right truncation", "Check the target length limit.");
            case "22P02" -> new Advice("Invalid text representation", "Check input values and type casts.");
            case "25P02" -> new Advice("Transaction aborted", "Identify the first error in this transaction.");
            case "57014" -> new Advice("Query canceled", "Check statement duration and the configured timeout.");
            case "42501" -> new Advice("Insufficient privilege", "Check permissions for the migrator role.");
            case "25001" -> new Advice("Active transaction", "Check whether the command requires autocommit.");
            case null, default -> new Advice("PostgreSQL execution error", "Consult PostgreSQL SQLSTATE documentation.");
        };
    }
}
