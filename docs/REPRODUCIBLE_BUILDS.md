# Reproducing the 0.1.0 executable

## Evidence

The two earlier executables for 6d162f8 were functionally equivalent in the exercised scenarios but byte-different. The Windows SHA-256 began `bd157459` and [Ubuntu](https://github.com/AFSALPC/migrationguard/actions/runs/50595247427) began `d6cb66b0`. Comparing ZIP entries by name found 19,864 entries each, 95 positions in a different order, 50 differing modification times and four different payloads. The project LICENSE, version.properties, testcontainers.properties and generated project pom.properties differed only in CRLF versus LF. All class files and manifest bytes matched. The manifest recorded Java 21, the JAR plugin, entry point and multi-release flag. No username or local path was observed in it.

For b8187d7 two independent Windows clones built in separate directories with Microsoft JDK 21.0.7 and the shared Maven dependency cache produced the same SHA-256 as the local clean verify and the downloaded [Ubuntu PostgreSQL 16 job](https://github.com/AFSALPC/migrationguard/actions/runs/50596391788) with Temurin 21.0.13.1. Both platforms used Maven 3.9.16. The executable was byte-for-byte reproducible across these builds.

```text
c9c2564462afeb8b5f588f4086538100f97fb94066d0d7f81f12afa198fc8765
```

The [Maven reproducible builds guide](https://maven.apache.org/guides/mini/guide-reproducible-builds.html) describes the fixed archive timestamp. This project pins compiler 3.15.0, resources 3.4.0, JAR 3.5.0, dependency 3.8.1 and Shade 3.6.2. The JAR plugin uses project.build.outputTimestamp for deterministic archive creation before shading. The build omits the project Maven descriptor to avoid generated native line endings. Git enforces LF on packaged text inputs. Maven filters only version.properties. Shade merges services and notices, and retains separate license copies. The packaging script copies the executable unchanged. No post-build JAR rewriting is involved.

## Repeat the comparison

Use a fresh checkout so Git applies .gitattributes. Set Java 21 and use two new directories. From the repository root in Bash with Docker available:

```bash
set -eu
rev=$(git rev-parse HEAD)
work=$(mktemp -d)
for dir in first second; do
  git clone --no-local . "$work/$dir"
  (cd "$work/$dir" && git switch --detach "$rev" && ./mvnw --version && ./mvnw -B -ntp clean verify)
done
sha256sum "$work"/*/target/migrationguard.jar
cmp "$work/first/target/migrationguard.jar" "$work/second/target/migrationguard.jar"
```

In PowerShell use `.\mvnw.cmd clean verify` in each checkout and compare `(Get-FileHash target/migrationguard.jar -Algorithm SHA256).Hash`. The isolated rehearsal used clean package with unit tests. Full verify adds integration tests, coverage and the separate SBOM. Check the PR run's head commit and download its migrationguard artifact into another directory before comparing. Inspect differing archives with `zipinfo -l` and compare uncompressed files by name. Do not infer reproducibility for other JDKs, future dependency inputs, SBOMs or distribution ZIPs from this JAR comparison.
