# Employee database examples

Build the JAR and start Docker. Run these commands individually from the repository root in PowerShell or a Unix shell. The baseline seeds one employee, department, role and assignment. Each command creates a fresh database.

## Passing example

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations
```

Expect exit 0. Three migrations add email addresses, a support assignment, an index and a PL/pgSQL function.

## Independent failures

Expect exit 1 for each command. Check `$LASTEXITCODE` in PowerShell or `echo $?` in a Unix shell immediately after execution.

### not-null · `23502`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/not-null
```

### duplicate-key · `23505`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/duplicate-key
```

### foreign-key · `23503`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/foreign-key
```

### check-constraint · `23514`

The baseline allows employees to work between 1 and 60 hours per week. Updating one employee to 61 hours fails `employees_hours_per_week_check`.

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/check-constraint
```

### syntax · `42601`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/syntax
```

### missing-table · `42P01`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/missing-table
```

### missing-column · `42703`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/missing-column
```

### duplicate-column · `42701`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/duplicate-column
```

### invalid-type · `22P02`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/invalid-type
```

### rollback · `23502`

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/rollback
```

In the rollback example V1 creates a table before an insert fails. V2 recreates the table successfully. Append `--fail-fast` to see V2 skipped or `--format json` to inspect the SQLState programmatically. The [workflow sample](github-actions/validate.yml) can be copied into this project's `.github/workflows` directory for manual dispatch.
