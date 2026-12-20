# Developer guide

Use [JDK 21 and Docker](installation.md). Import `pom.xml` as a Maven project. Application sources live under `src/main/java/io/github/afsalpc/migrationguard`. The version resource is filtered from the Maven project version.

| Scope | Unix | Windows PowerShell |
| --- | --- | --- |
| Surefire unit tests | `./mvnw clean test` | `.\mvnw.cmd clean test` |
| Unit tests and shaded JAR | `./mvnw clean package` | `.\mvnw.cmd clean package` |
| Full build, Failsafe and JaCoCo | `./mvnw clean verify` | `.\mvnw.cmd clean verify` |

Use clean builds when comparing coverage. Surefire and Failsafe append to the same JaCoCo execution file. Verification enforces 80% combined line coverage. Inspect `target/surefire-reports`, `target/failsafe-reports` and `target/site/jacoco/index.html`. Docker failures fail verification. Run unit tests separately during offline development.

After changing packaging, run the actual JAR from [getting started](getting-started.md). Verify JSON separately from stderr and check the original failure code in [rollback](../examples/README.md). Avoid remote databases and real credentials.

## Inspecting the JAR

Run `jar tf target/migrationguard.jar` after packaging. The archive includes `META-INF/LICENSE` from the repository, the merged `META-INF/NOTICE` and per-artifact copies of available runtime license and notice files under `META-INF/third-party/`. The shade step can warn about overlapping manifests and license metadata. Review third-party terms before redistribution, including dependencies that publish their license separately.

## PostgreSQL compatibility

Local verification defaults to PostgreSQL 16. To exercise a different supported server, use a Maven test property. This selects the integration test image separately from the CLI flag.

```powershell
.\mvnw.cmd clean verify "-Dtest.postgres.major=18"
```

```sh
./mvnw clean verify -Dtest.postgres.major=18
```

The [CI workflow](../.github/workflows/ci.yml) checks pull requests and pushes to main on PostgreSQL 15, 16, 17 and 18. Each job checks the actual server major, role permissions, cleanup and SQL outcomes. It also runs valid and rollback examples via the shaded JAR, parses the negative JSON report and archives per-version results. The PostgreSQL 16 job uploads the executable. No publishing step is configured.
