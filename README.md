<p align="center">
  <img src="docs/assets/logo.png" alt="MigrationGuard Logo" width="140">
</p>

<h1 align="center">MigrationGuard</h1>

<p align="center">
  <strong>Test your migrations before they reach production.</strong>
</p>

<p align="center">
  <a href="https://github.com/AFSALPC/migrationguard/actions/workflows/ci.yml"><img src="https://github.com/AFSALPC/migrationguard/actions/workflows/ci.yml/badge.svg?branch=main" alt="Java CI on main"></a>
  <a href="https://github.com/AFSALPC/migrationguard/releases/latest"><img src="https://img.shields.io/github/v/release/AFSALPC/migrationguard?color=2563EB" alt="Latest GitHub release"></a>
  <a href="pom.xml"><img src="https://img.shields.io/badge/Java-21-2563EB" alt="Java 21"></a>
  <a href="#compatibility"><img src="https://img.shields.io/badge/PostgreSQL-15--18-336791" alt="PostgreSQL 15–18"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-276749" alt="Apache License 2.0"></a>
</p>

<p align="center">
  <a href="https://afsalpc.github.io/migrationguard/">Website</a> ·
  <a href="https://afsalpc.github.io/migrationguard/docs/introduction/">Documentation</a> ·
  <a href="https://afsalpc.github.io/migrationguard/docs/getting-started/">Getting&nbsp;Started</a> ·
  <a href="https://afsalpc.github.io/migrationguard/docs/successful-migration/">Examples</a> ·
  <a href="https://github.com/AFSALPC/migrationguard/releases">GitHub&nbsp;Releases</a> ·
  <a href="https://afsalpc.github.io/migrationguard/docs/contributing/">Contributing</a>
</p>

Run a PostgreSQL migration against a fresh database before it reaches deployment. MigrationGuard starts a disposable Docker container, applies your baseline and ordered SQL files, and returns a CI-friendly exit code.

A local run of the valid example on PostgreSQL 16 produced this output. Timings vary.

```text
MigrationGuard v0.1.0
Database: PostgreSQL 16

Baseline
[PASS] schema.sql (19 ms)
Migrations
[PASS] V001__employee_email.sql (4 ms)
[PASS] V002__add_support.sql (4 ms)
[PASS] V10__employee_label.sql (9 ms)

Summary: 3 total, 3 passed, 0 failed, 0 skipped (38 ms)
Validation passed.
```

## Quick start

Allow about five minutes with Java, Docker and cached dependencies ready. First downloads may take longer.

[v0.1.0](docs/releases/v0.1.0.md) is a source-only release. Prebuilt binaries are not included. Build from the tag or extract a GitHub source archive and skip the Git commands.

```sh
git clone https://github.com/AFSALPC/migrationguard.git
cd migrationguard
git checkout v0.1.0
```

Install a JDK 21 and Docker Engine or Docker Desktop in Linux container mode. Start Docker and confirm `docker version` lists a server. The Maven Wrapper downloads Maven and dependencies on first use. No local PostgreSQL installation is needed. See [installation](docs/installation.md) for setup details.

### Windows PowerShell

```powershell
docker version
.\mvnw.cmd clean package
java -jar target/migrationguard.jar --version
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations
$LASTEXITCODE
```

### Linux and macOS

```sh
docker version
./mvnw clean package
java -jar target/migrationguard.jar --help
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations
echo $?
```

The last command prints `0` on success. Try [an empty database](docs/getting-started.md) or explore [all ten failure cases](examples/README.md).

## Why run migrations in advance?

A migration can have the correct name and checksum and still fail on a foreign key, a missing column or a duplicate value. A representative baseline and synthetic fixtures let you reproduce those failures locally without production access.

### Alongside migration tools

| Command | Question it answers |
| --- | --- |
| [Flyway Validate](https://documentation.red-gate.com/flyway/reference/commands/validate) | Do available migrations agree with schema history, including names, types and checksums? |
| [Liquibase Validate](https://docs.liquibase.com/commands/utility/validate.html) | Does the changelog satisfy Liquibase structural, identity and checksum checks? |
| MigrationGuard `validate` | Can these plain SQL scripts actually execute against this disposable PostgreSQL baseline? |

Keep Flyway or Liquibase for change tracking and deployment. Add execution testing for plain SQL that matches your deployment sequence. MigrationGuard does not interpret changelogs, placeholders or history tables.

## What it checks

- Validates names, numeric order, unique versions and readable, nonempty UTF-8 files before Docker starts.
- Executes whole SQL files, including multi-statement DDL, data changes, dollar-quoted functions and comments.
- Commits each successful file and rolls back failures. Continue to find more errors or use `--fail-fast`.
- Rejects explicit transaction commands and baselines that would run twice, before starting Docker.
- Reports SQLState, available PostgreSQL metadata, suggestions and durations in plain text or JSON.
- Generates temporary credentials, uses a restricted role and removes the database on exit.

## How it works

```mermaid
flowchart TD
  A[CLI options] --> B[Check and order SQL files]
  B --> C[Start disposable PostgreSQL]
  C --> D[Create restricted role]
  D --> E[Apply optional baseline]
  E --> F[Execute migrations via JDBC]
  F --> G[Record results and clean up]
  G --> H[Console or JSON and exit code]
```

[Architecture and transaction policy](docs/architecture.md)

## Installation

Build from source with the [installation guide](docs/installation.md). The [optional launchers](docs/installation.md#optional-command-launchers) also support `migrationguard --help`, `migrationguard --version` and `migrationguard validate --migrations DIR` after adding `bin` to your shell's PATH.

## Command reference

```text
java -jar target/migrationguard.jar validate --migrations DIR [options]
```

| Option | Behavior |
| --- | --- |
| `--migrations DIR` | Required. Read the immediate SQL files in this directory. |
| `--baseline FILE` | Run once before migrations. Defaults to an empty user schema. |
| `--postgres-version N` | Choose 15, 16 (default), 17 or 18. Uses `postgres:<N>-alpine`. |
| `--format console\|json` | Plain text by default. |
| `--output FILE` | Write a new UTF-8 file instead of stdout. Parent directory must exist. |
| `--timeout SECONDS` | 1–3600, default 60. Applies to readiness and SQL execution separately. |
| `--fail-fast` | Skip subsequent files after a failure. Baseline failure always skips all migrations. |
| `--verbose` | Progress to stderr. |
| `-h, --help` / `-V, --version` | Available on the root command and `validate`. |

Use `V1__init.sql`, `V2__add_email.sql`, `V10__indexes.sql`. The version is numeric, so `V001` conflicts with `V1`. See the [exact naming rules](docs/configuration.md).

## Compatibility

| PostgreSQL major | Server observed during local audit | Verification |
| --- | --- | --- |
| 15 | 15.20 | Compatibility tests |
| 16 (default) | 16.13 | Full Maven verification |
| 17 | 17.12 | Compatibility tests |
| 18 | 18.7 | Compatibility tests |

The [initial main Ubuntu CI matrix](https://github.com/AFSALPC/migrationguard/actions/runs/50593941683) ran the full suite on 15.20, 16.16, 17.12 and 18.7. Patch versions can change with upstream Alpine tags. See [test scope and limitations](docs/DEVELOPMENT_STATUS.md).

## Reproduce a failure

The baseline creates employees, departments, roles and assignments. The rollback scenario attempts two operations in `V1__rollback.sql`.

```sql
CREATE TABLE onboarding (employee_id integer);
INSERT INTO employees (id, name) VALUES (2, NULL);
```

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/rollback
```

Local output

```text
MigrationGuard v0.1.0
Database: PostgreSQL 16

Baseline
[PASS] schema.sql (20 ms)
Migrations
[FAIL] V1__rollback.sql (6 ms)
  SQLState: 23502
  Message: null value in column "name" of relation "employees" violates not-null constraint
  Table: employees
  Column: name
  Suggestion: Supply a value or define a suitable default.
[PASS] V2__retry_onboarding.sql (4 ms)

Summary: 2 total, 1 passed, 1 failed, 0 skipped (45 ms)
Validation failed.
```

The second migration creates `onboarding` successfully because PostgreSQL rolled back the first file. The process still exits with `1`.

### PostgreSQL errors

| SQLState | Explanation |
| --- | --- |
| `23502`, `23503`, `23505`, `23514` | NOT NULL, foreign key, uniqueness and CHECK violations |
| `42601` | Syntax error |
| `42P01`, `42703` | Undefined table or column |
| `42P07`, `42701` | Duplicate table or column |
| `22001`, `22P02` | String too long or invalid text representation |
| `25P02`, `25001` | Aborted transaction or command incompatible with an active transaction |
| `57014`, `42501` | Cancellation or insufficient privilege |

Other SQL errors retain the server code and a generic explanation. See [PostgreSQL error codes](https://www.postgresql.org/docs/current/errcodes-appendix.html).

## JSON reporting

Choose a new output path for each run. This example intentionally exits with `1`.

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/not-null --format json --output target/report.json
```

Example report with illustrative timings

```json
{
  "database": "PostgreSQL",
  "postgresVersion": "16",
  "status": "FAILED",
  "durationMs": 45,
  "baseline": {"file": "schema.sql", "status": "PASSED", "durationMs": 35},
  "total": 1, "passed": 0, "failed": 1, "skipped": 0,
  "migrations": [{
    "file": "V1__not_null.sql", "version": 1, "status": "FAILED", "durationMs": 9,
    "sqlState": "23502", "table": "employees", "column": "name",
    "message": "null value in column \"name\" of relation \"employees\" violates not-null constraint",
    "explanation": "Supply a value or define a suitable default."
  }]
}
```

## CI/CD and exit codes

Use a Linux runner with Docker and Java 21. A nonzero exit fails the step. The [example workflow](examples/github-actions/validate.yml) also saves the JSON report.

```yaml
- name: Validate migrations
  run: java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations --fail-fast
```

| Code | Meaning |
| --- | --- |
| 0 | All files passed |
| 1 | Baseline or migration SQL failed |
| 2 | Invalid arguments, input or output path |
| 3 | Docker, database connectivity or transaction recovery failed |
| 4 | Unexpected application failure |

## Limits and security

Run **trusted SQL only**. Docker access is powerful. Use disposable runners, synthetic data and reviewed migrations. The database runs without privileged mode or host bind mounts. The separate Testcontainers cleanup helper needs Docker socket access. Reports can include filenames and database identifiers.

A fresh database only models the supplied baseline. Production data, extensions, permissions, load and locking can change results. Leave transaction control to the CLI. Explicit transaction commands cause a preflight error. Avoid `psql` commands, `COPY FROM STDIN`, `CREATE DATABASE` and `CREATE INDEX CONCURRENTLY`. Scripts are loaded into memory. Read [SECURITY.md](SECURITY.md) before using shared infrastructure.

## FAQ

**Can I point it at my staging database?** The CLI accepts only local files and a PostgreSQL major. It obtains the connection from Testcontainers.

**Why did the job fail when the last file passed?** One failed file is enough for exit 1. Review the first SQLState or rerun with `--fail-fast`.

**Why is there no JSON file?** Invalid inputs and infrastructure failures are reported on stderr. The output directory must exist and the filename must be new.

### Troubleshooting

Check `java -version`, `docker version` and the migration filenames first. On Windows, select a Linux container engine. For timeout, permission and report path errors, see [troubleshooting](docs/troubleshooting.md).

## Documentation

Browse the [official documentation](https://afsalpc.github.io/migrationguard/docs/introduction/) or jump to [Quick start](#quick-start) and [Installation](#installation) in this README.

[Commands](#command-reference) · [Failure example](#reproduce-a-failure) · [JSON](#json-reporting) · [CI/CD](#cicd-and-exit-codes)

[Getting started](docs/getting-started.md) · [CLI reference](docs/cli-reference.md) · [Configuration](docs/configuration.md) · [Verification history](docs/DEVELOPMENT_STATUS.md) · [Changelog](CHANGELOG.md) · [Branding](docs/BRANDING.md)

## Contributing

| Task | PowerShell | Linux / macOS |
| --- | --- | --- |
| Unit tests | `.\mvnw.cmd clean test` | `./mvnw clean test` |
| Build executable | `.\mvnw.cmd clean package` | `./mvnw clean package` |
| Full verification with Docker | `.\mvnw.cmd clean verify` | `./mvnw clean verify` |

Full verification includes Failsafe integration tests and an 80% JaCoCo line coverage gate. Open `target/site/jacoco/index.html` after verification. CI runs the suite and packaged CLI against PostgreSQL 15 through 18. Local verification uses 16 unless [overridden for testing](docs/development.md).

See [development setup](docs/development.md), [contribution guidelines](CONTRIBUTING.md) and [proposed issues](docs/GITHUB_ISSUES.md).

## Roadmap

The [roadmap](ROADMAP.md) covers reporting, configuration, integration and CLI compatibility.

## License

Maintained by [Afsal PC](https://github.com/AFSALPC). Licensed under the [Apache License 2.0](LICENSE). See the [Maven Wrapper notice](NOTICE) and [third-party notices](docs/THIRD_PARTY_NOTICES.md).
