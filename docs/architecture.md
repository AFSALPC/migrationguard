# Architecture

`MigrationGuardApplication` configures Picocli, version metadata and the unexpected-error handler. `ValidateCommand` coordinates a single run. There is no application server or persistent state.

1. `Settings` restricts the PostgreSQL image choice, timeout and report destination. `MigrationDiscovery` reads UTF-8 snapshots and orders them by `BigInteger`. A malformed SQL file prevents startup.
2. `DisposablePostgres` uses the [Testcontainers PostgreSQL module](https://java.testcontainers.org/modules/databases/postgres/) with a dynamic port. The bootstrap session creates a separate login with `USAGE` and `CREATE` on `public`. It closes before a user script runs.
3. `MigrationExecutor` receives the restricted JDBC connection. It runs the optional baseline first and each migration in order on this connection.
4. `SqlFailure` classifies the original SQLState. Immutable results keep timing and available fields. A failed baseline stops the plan. Otherwise `--fail-fast` controls whether subsequent files are skipped.
5. Try-with-resources closes the connection before stopping the container. `ReportFormat` produces plain text or Jackson JSON. The CLI returns a process code after writing the report.

## SQL execution

[pgJDBC](https://jdbc.postgresql.org/documentation/use/) uses simple query mode. A JDBC statement receives the complete file with escape processing disabled. PostgreSQL understands SQL comments, quoted values, multiple statements and dollar-quoted PL/pgSQL bodies. The executor does not split or rewrite the SQL.

Autocommit is off. Each file gets a transaction and a local statement timeout. Commit failures, including deferred constraints, enter the same rollback path as execution failures. On recovery failure the original exception retains the rollback exception as suppressed and processing stops with exit 3. A successful rollback leaves the session usable. Earlier committed files remain visible until the container is removed. Later errors can be consequences of missing changes.

Before startup, `TransactionPolicy` uses pgJDBC's lexical helpers to skip quoted strings, identifiers, dollar-quoted bodies and nested comments. It checks statement leaders for transaction commands, including the `END` and `ABORT` aliases, while allowing SQL-language `BEGIN ATOMIC` functions. Each file starts with `standard_conforming_strings` enabled to match this scan. This is a guard against accidental transaction boundaries, not a full SQL parser or security boundary.

Scripts can still change session state. Commands requiring autocommit, client meta-commands and streaming data imports are outside this policy. Result sets can consume memory.

## Diagnostics

PostgreSQL may provide a character position within the submitted query, a table, column or constraint. There is no guessed line number. Only recognized primary message forms are retained. Other messages are summarized from SQLState. Row details, server context and SQL text are excluded. See [security](../SECURITY.md).
