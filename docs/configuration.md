# Configuration

All application settings are command-line options. There is no configuration file, connection URL or user-provided database password. Relative paths resolve against the current directory. Quote paths containing spaces.

## Input contract

- Supply one readable directory containing at least one SQL migration. Discovery is nonrecursive. Files without an SQL suffix are ignored.
- The complete case-sensitive filename pattern is `V([0-9]+)__[A-Za-z0-9][A-Za-z0-9_-]*\.sql`. Use an uppercase V, digits, two underscores and a description starting with an ASCII letter or digit. A file ending in `.SQL` is detected and rejected.
- Versions are nonnegative arbitrary-precision integers. Gaps are allowed. `V01__a.sql` and `V1__b.sql` conflict. Repeatable and dotted versions are unsupported.
- The optional baseline can have any filename. Both inputs require readable regular files, valid UTF-8, no NUL and content beyond whitespace. An initial UTF-8 BOM is removed. PostgreSQL treats comment-only scripts as no-ops. The same file cannot be both the baseline and a migration.
- Files are read into memory during preflight. Keep them small. Baseline and migration files must be regular files. Symbolic links at the file itself are rejected. Use trusted parent directories and keep inputs stable while discovery runs.
- File transactions belong to MigrationGuard. Remove top-level `BEGIN`, `START TRANSACTION`, `COMMIT`, `END`, `ROLLBACK`, `ABORT`, `SAVEPOINT`, `RELEASE` and `PREPARE TRANSACTION` commands from both inputs. Detection during preflight returns exit 2 before Docker starts.

## Runtime

Select one of `15`, `16`, `17` or `18` per invocation. The default is `postgres:16-alpine`. Tags follow upstream patch releases. Testcontainers uses the local Docker configuration. Avoid untrusted registry substitutions and remote daemons.

The default timeout is 60 seconds. It bounds PostgreSQL readiness after startup, connection attempts, JDBC script execution and the server statement timeout separately. Image pulls, Docker discovery, cleanup and the entire validation run can take longer. The socket read timeout includes 10 additional seconds for cancellation. Use a separate CI job timeout.

Reports use stdout unless `--output` names a new file in an existing writable directory. Existing files are protected even if created after preflight. Use a unique path for repeat runs. See [report directory recovery](troubleshooting.md#recover-from-a-missing-report-directory) for both shells.
