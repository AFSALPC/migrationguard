# Security policy

## Supported versions

Only the current development branch is maintained during the 0.1.0 snapshot phase. There are no published releases or supported historical versions.

## Private disclosure

Use [GitHub private vulnerability reporting](https://github.com/AFSALPC/migrationguard/security/advisories/new) if enabled. If unavailable, contact [Afsal PC](https://github.com/AFSALPC) via a private channel listed on the profile. If no channel is available, open a public issue asking for a private contact method without revealing vulnerability details.

Include the affected revision, environment, impact and a minimal synthetic reproduction. Omit credentials, real records and production URLs. Allow time for investigation and coordinate public disclosure with the maintainer. Do not test against other people's systems.

## File and report handling

SQL files that are symbolic links are rejected. Parent directories, hard links and concurrent file replacements remain the caller's responsibility. Keep the checkout and output directory private. Validate reviewed changes on disposable runners. Treat CI reports as potentially sensitive and review their contents before sharing.

## Execution boundary

- Only run reviewed, trusted SQL and trusted builds. A container is insufficient protection against malicious inputs. Use disposable runners with no production secrets or sensitive network access.
- The only database endpoint comes from Testcontainers. The program generates temporary credentials and uses a [restricted login](https://www.postgresql.org/docs/current/sql-createrole.html) for scripts. The bootstrap connection closes before script execution.
- The database has a dynamically published port. It has no host file bind or Docker socket mount. The separate Ryuk cleanup helper uses the Docker socket with privileged mode disabled. Docker daemon access is powerful. Restrict access to the host, network and image sources.
- SQL can consume CPU, memory, disk and network resources. Timeouts are best effort. Apply runner limits. Files and result sets may occupy significant JVM memory. Scripts must leave transaction control to the application.
- Reports can contain paths, filenames, identifiers and recognized server messages. Raw server details and SQL are suppressed by the CLI. PostgreSQL and Docker may still log SQL or inspectable environment values. Keep logs, reports and daemon access private.
- Explicit cleanup runs on normal success and failure. A host crash, daemon failure or forced termination can interrupt cleanup. Inspect containers and volumes before removing only confirmed leftovers.
- Review dependency notices, the current base image and the [Testcontainers configuration](https://java.testcontainers.org/features/configuration/) before distributing builds.
