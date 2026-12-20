# Third-party notices for MigrationGuard 0.1.0

**Binary distribution needs maintainer review.** This inventory records the resolved Maven graph and resources observed during release preparation. Dependencies retain their own terms. Inspect the linked POM and its parent for inherited declarations.

## Executable JAR

The project Apache-2.0 text is in `META-INF/LICENSE`. Shade merges notices at `META-INF/NOTICE` and service providers under `META-INF/services/`. Bare filenames below are relative to `META-INF/third-party/<artifact>-<version>-jar/META-INF/`. U means `META-INF/upstream/`. The inventory itself is `META-INF/THIRD_PARTY_NOTICES.md`.

| Artifact and published POM | Version | Declared license | Files |
| --- | --- | --- | --- |
| [picocli](https://repo.maven.apache.org/maven2/info/picocli/picocli/4.7.7/picocli-4.7.7.pom) | 4.7.7 | Apache-2.0 | Project Apache text only |
| [postgresql](https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.pom) | 42.7.15 | BSD-2-Clause | LICENSE + OnGres files |
| [checker-qual](https://repo.maven.apache.org/maven2/org/checkerframework/checker-qual/3.55.1/checker-qual-3.55.1.pom) | 3.55.1 | MIT | LICENSE.txt |
| [testcontainers-postgresql](https://repo.maven.apache.org/maven2/org/testcontainers/testcontainers-postgresql/2.0.5/testcontainers-postgresql-2.0.5.pom) | 2.0.5 | MIT | U/testcontainers.txt |
| [testcontainers-jdbc](https://repo.maven.apache.org/maven2/org/testcontainers/testcontainers-jdbc/2.0.5/testcontainers-jdbc-2.0.5.pom) | 2.0.5 | MIT | U/testcontainers.txt |
| [testcontainers-database-commons](https://repo.maven.apache.org/maven2/org/testcontainers/testcontainers-database-commons/2.0.5/testcontainers-database-commons-2.0.5.pom) | 2.0.5 | MIT | U/testcontainers.txt |
| [testcontainers](https://repo.maven.apache.org/maven2/org/testcontainers/testcontainers/2.0.5/testcontainers-2.0.5.pom) | 2.0.5 | MIT | U/testcontainers.txt + parser files below |
| [commons-compress](https://repo.maven.apache.org/maven2/org/apache/commons/commons-compress/1.28.0/commons-compress-1.28.0.pom) | 1.28.0 | Apache-2.0 | LICENSE.txt, NOTICE.txt |
| [commons-codec](https://repo.maven.apache.org/maven2/commons-codec/commons-codec/1.19.0/commons-codec-1.19.0.pom) | 1.19.0 | Apache-2.0 | LICENSE.txt, NOTICE.txt |
| [commons-io](https://repo.maven.apache.org/maven2/commons-io/commons-io/2.20.0/commons-io-2.20.0.pom) | 2.20.0 | Apache-2.0 | LICENSE.txt, NOTICE.txt |
| [commons-lang3](https://repo.maven.apache.org/maven2/org/apache/commons/commons-lang3/3.18.0/commons-lang3-3.18.0.pom) | 3.18.0 | Apache-2.0 | LICENSE.txt, NOTICE.txt |
| [duct-tape](https://repo.maven.apache.org/maven2/org/rnorth/duct-tape/duct-tape/1.0.8/duct-tape-1.0.8.pom) | 1.0.8 | MIT | U/duct-tape.txt |
| [annotations](https://repo.maven.apache.org/maven2/org/jetbrains/annotations/17.0.0/annotations-17.0.0.pom) | 17.0.0 | Apache-2.0 | Project Apache text only |
| [docker-java-api](https://repo.maven.apache.org/maven2/com/github/docker-java/docker-java-api/3.7.1/docker-java-api-3.7.1.pom) | 3.7.1 | Apache-2.0 | Project Apache text only |
| [docker-java-transport-zerodep](https://repo.maven.apache.org/maven2/com/github/docker-java/docker-java-transport-zerodep/3.7.1/docker-java-transport-zerodep-3.7.1.pom) | 3.7.1 | Apache-2.0 | LICENSE, NOTICE |
| [docker-java-transport](https://repo.maven.apache.org/maven2/com/github/docker-java/docker-java-transport/3.7.1/docker-java-transport-3.7.1.pom) | 3.7.1 | Apache-2.0 | Project Apache text only |
| [jna](https://repo.maven.apache.org/maven2/net/java/dev/jna/jna/5.18.1/jna-5.18.1.pom) | 5.18.1 | Apache-2.0 OR LGPL-2.1-or-later | LICENSE |
| [jackson-databind](https://repo.maven.apache.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.23.1/jackson-databind-2.23.1.pom) | 2.23.1 | Apache-2.0 | LICENSE, NOTICE |
| [jackson-annotations](https://repo.maven.apache.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.23/jackson-annotations-2.23.pom) | 2.23 | Apache-2.0 | LICENSE, NOTICE |
| [jackson-core](https://repo.maven.apache.org/maven2/com/fasterxml/jackson/core/jackson-core/2.23.1/jackson-core-2.23.1.pom) | 2.23.1 | Apache-2.0 | LICENSE, NOTICE + parser files below |
| [slf4j-api](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-api/2.0.20/slf4j-api-2.0.20.pom) | 2.0.20 | MIT | LICENSE.txt |
| [logback-classic](https://repo.maven.apache.org/maven2/ch/qos/logback/logback-classic/1.6.10/logback-classic-1.6.10.pom) | 1.6.10 | EPL-2.0 OR LGPL-2.1-only | U/logback.txt + both terms |
| [logback-core](https://repo.maven.apache.org/maven2/ch/qos/logback/logback-core/1.6.10/logback-core-1.6.10.pom) | 1.6.10 | EPL-2.0 OR LGPL-2.1-only | U/logback.txt + both terms |

## Embedded components and overlaps

- PostgreSQL JDBC carries OnGres scram-client and scram-common 3.2, saslprep and stringprep 2.2. Preserve their four BSD license files under `META-INF/licenses/com.ongres.*/`.
- Jackson Core contains `FastDoubleParser-LICENSE` (MIT), `FastDoubleParser-ThirdParty-LICENSE` (including Boost-1.0) and `Schubfach-LICENSE` (MIT). Testcontainers carries `FastDoubleParser-LICENSE` (Apache text), `FastDoubleParser-NOTICE` (references MIT) and `thirdparty-LICENSE` (including fast_float and bigint). Parser versions are not independently resolved. Review the differing texts against the bundled sources before shipping. The shared path can hold only one copy. The per-artifact directories retain both originals.
- Overlapping manifests are expected. The executable supplies its own entry point and multi-release flag. Shade strips dependency signatures and module descriptors. Do not treat the executable as signed by upstream authors.
- Docker Java zerodep includes transport-httpclient5 3.7.1, HttpClient5 5.5.1, HttpCore5 and HttpCore5-H2 5.3.6 per embedded Maven properties. Reconcile Apache-2.0 notices for all four with the combined transport resources.
- [Testcontainers build](https://github.com/testcontainers/testcontainers-java/blob/2.0.5/core/build.gradle) also shades Awaitility 4.3.0, docker-java-core 3.7.1, Guava 33.3.1-jre, SnakeYAML 2.6, Trilead SSH2 repackaged 4.1.2 and zt-exec 1.12. Relocated classes also include Bouncy Castle, Hamcrest, Checker Framework, Error Prone and Jackson. Their exact transitive versions and complete attribution set need confirmation against upstream resolution. Maven's dependency list alone cannot establish these.

## Review before redistribution

1. Keep the [Testcontainers](https://github.com/testcontainers/testcontainers-java/blob/2.0.5/LICENSE), [duct-tape](https://github.com/rnorth/duct-tape/blob/1.0.8/LICENSE) and [Logback](https://github.com/qos-ch/logback/blob/v_1.6.10/LICENSE.txt) notices under U. Record the selected Logback terms and how recipients can access [corresponding source](https://github.com/qos-ch/logback/tree/v_1.6.10). Review source availability, modifications and any relinking obligations for the chosen terms. U includes [EPL-2.0.txt](https://spdx.org/licenses/EPL-2.0.html) and [LGPL-2.1-only.txt](https://spdx.org/licenses/LGPL-2.1-only.html) from SPDX.
2. Document the [JNA](https://github.com/java-native-access/jna/tree/5.18.1) license choice and check bundled native libraries including libffi separately. Review copyright and NOTICE requirements for the Apache-only rows and all nested components. Supply any missing texts before approving binaries.
3. Rebuild with `./mvnw clean verify dependency:list`, inspect `jar tf target/migrationguard.jar` and compare the preserved files with upstream archives. Ship this inventory alongside the exact verified JAR and project license. Docker images, the JDK and build plugins are outside this executable inventory.

## Test scope

| Artifact and published POM | Version | Declared license | Files |
| --- | --- | --- | --- |
| [junit-jupiter](https://repo.maven.apache.org/maven2/org/junit/jupiter/junit-jupiter/6.1.3/junit-jupiter-6.1.3.pom) | 6.1.3 | EPL-2.0 | Excluded |
| [junit-jupiter-api](https://repo.maven.apache.org/maven2/org/junit/jupiter/junit-jupiter-api/6.1.3/junit-jupiter-api-6.1.3.pom) | 6.1.3 | EPL-2.0 | Excluded |
| [opentest4j](https://repo.maven.apache.org/maven2/org/opentest4j/opentest4j/1.3.0/opentest4j-1.3.0.pom) | 1.3.0 | Apache-2.0 | Excluded |
| [junit-platform-commons](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-commons/6.1.3/junit-platform-commons-6.1.3.pom) | 6.1.3 | EPL-2.0 | Excluded |
| [apiguardian-api](https://repo.maven.apache.org/maven2/org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.pom) | 1.1.2 | Apache-2.0 | Excluded |
| [jspecify](https://repo.maven.apache.org/maven2/org/jspecify/jspecify/1.0.0/jspecify-1.0.0.pom) | 1.0.0 | Apache-2.0 | Excluded |
| [junit-jupiter-params](https://repo.maven.apache.org/maven2/org/junit/jupiter/junit-jupiter-params/6.1.3/junit-jupiter-params-6.1.3.pom) | 6.1.3 | EPL-2.0 | Excluded |
| [junit-jupiter-engine](https://repo.maven.apache.org/maven2/org/junit/jupiter/junit-jupiter-engine/6.1.3/junit-jupiter-engine-6.1.3.pom) | 6.1.3 | EPL-2.0 | Excluded |
| [junit-platform-engine](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-engine/6.1.3/junit-platform-engine-6.1.3.pom) | 6.1.3 | EPL-2.0 | Excluded |
| [assertj-core](https://repo.maven.apache.org/maven2/org/assertj/assertj-core/3.27.7/assertj-core-3.27.7.pom) | 3.27.7 | Apache-2.0 | Excluded |
| [byte-buddy](https://repo.maven.apache.org/maven2/net/bytebuddy/byte-buddy/1.18.3/byte-buddy-1.18.3.pom) | 1.18.3 | Apache-2.0 | Excluded |
| [mockito-core](https://repo.maven.apache.org/maven2/org/mockito/mockito-core/5.25.0/mockito-core-5.25.0.pom) | 5.25.0 | MIT | Excluded |
| [byte-buddy-agent](https://repo.maven.apache.org/maven2/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.pom) | 1.18.17 | Apache-2.0 | Excluded |
