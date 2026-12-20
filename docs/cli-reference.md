# CLI reference

```text
java -jar target/migrationguard.jar --help
java -jar target/migrationguard.jar --version
java -jar target/migrationguard.jar validate --migrations DIR [options]
```

| Argument | Value and default |
| --- | --- |
| `--migrations` | Required directory, [numeric filename rules](configuration.md) |
| `--baseline` | Optional UTF-8 SQL file |
| `--postgres-version` | Major version 15, 16, 17 or 18, default 16 |
| `--timeout` | Integer seconds 1 through 3600, default 60 |
| `--format` | `console` or `json`, case-insensitive, default console |
| `--output` | New file, default stdout |
| `--fail-fast` | Flag, off by default |
| `--verbose` | Flag, progress on stderr, off by default |
| `-h` or `--help` | Print usage and return 0 |
| `-V` or `--version` | Print version and return 0 |

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations --postgres-version 16 --timeout 90 --verbose --format json --output target/validation.json
```

## Results

Console status labels are `PASS`, `FAIL` and `SKIP`. JSON uses `PASSED`, `FAILED` and `SKIPPED`. The top level includes `database`, `postgresVersion`, `status`, `durationMs`, optional `baseline`, ordered `migrations`, `total`, `passed`, `failed` and `skipped`. Counters exclude the baseline. A failed baseline yields overall `FAILED` even when `failed` is zero.

File records include `file`, numeric `version` for migrations, `status` and `durationMs`. Skipped files have zero duration. Errors include `sqlState`, `message`, `explanation` and available `table`, `column`, `constraint` and `position`. Durations measure SQL work with transaction completion, excluding discovery, Docker startup, cleanup and rendering. Missing fields are omitted.

| Exit | Interpretation |
| --- | --- |
| 0 | Validation passed or informational option requested |
| 1 | SQL failed, including timeout cancellation reported by PostgreSQL |
| 2 | Usage, input (including explicit transaction commands), configuration or report write error |
| 3 | Infrastructure, lost database session or failed rollback |
| 4 | Unexpected application exception |

Parse JSON on validation exits 0 and 1. Setup and internal errors use stderr and may have no report. Check the process exit code before consuming output. The same contract applies to [CI](../examples/github-actions/validate.yml).
