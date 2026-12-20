# Troubleshooting

| Symptom | Check |
| --- | --- |
| Release 21 unsupported or class version error | Compare `java -version` and `./mvnw -version` (PowerShell `.\mvnw.cmd -version`). Select JDK 21 for both. |
| Wrapper fails on first run | Check Maven Central connectivity, proxy settings and cache permissions. Verify the distribution URL and checksum before retrying. |
| Permission denied on `./mvnw` | On Unix run `chmod +x mvnw` in the checkout. |
| Exit 2 before Docker starts | Check the directory, suffix case, UTF-8 and [filename rules](configuration.md). Choose a new output file. |
| Exit 3 on Windows | Start Docker Desktop in Linux container mode. Check that `docker version` includes the server. |
| Docker works but Testcontainers fails | Check `docker pull postgres:16-alpine` and registry access for the Ryuk helper. Allow its Docker socket access. Remove privileged Ryuk overrides. |
| Readiness times out | Check Docker CPU and memory, then try `--timeout 120 --verbose`. First pulls can take longer. |
| Baseline fails or later files fail unexpectedly | Inspect the first SQLState. Try `--fail-fast` and confirm representative seed data and object ownership. |
| `42501` or `25001` | Check whether the SQL requires elevated privileges or execution outside a transaction. |
| Missing table or position in JSON | PostgreSQL does not provide every field for every error. |
| Container remains after interruption | Inspect `docker ps -a --filter label=org.testcontainers=true` and verify ownership before removing anything. Ryuk may remain briefly after the JVM exits. |

## Recover from a missing report directory

After packaging, try a fresh report directory. The first attempt returns exit 2 before Docker starts. Create the directory, retry and confirm exit 0. A third attempt to write the same path returns 2 and preserves the first report.

### PowerShell

```powershell
$dir = "target/reports-$([guid]::NewGuid())"
$report = "$dir/validation.json"
$argsList = @('-jar', 'target/migrationguard.jar', 'validate', '--baseline', 'examples/baseline/schema.sql', '--migrations', 'examples/valid-migrations', '--format', 'json', '--output', $report)
java @argsList
$LASTEXITCODE
New-Item -ItemType Directory -Path $dir
java @argsList
$LASTEXITCODE
$before = (Get-FileHash $report).Hash
java @argsList
$LASTEXITCODE
$before -eq (Get-FileHash $report).Hash
```

### Linux and macOS

```sh
dir="target/reports-$$"
report="$dir/validation.json"
validate_example() {
  java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations --format json --output "$report"
}
validate_example || echo "Exit $?"
mkdir "$dir"
validate_example && echo "Exit $?"
before=$(cksum "$report")
validate_example || echo "Exit $?"
test "$before" = "$(cksum "$report")" && echo "Report unchanged"
```

For a reproducible bug, share a synthetic example and sanitized output using the [bug form](../.github/ISSUE_TEMPLATE/bug_report.yml).
