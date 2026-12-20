# Internal distribution ZIP walkthrough

The official [v0.1.0 release](v0.1.0.md) contains source only. These instructions apply to a locally assembled test bundle.

Verify the distribution ZIP against a trusted SHA256SUMS.txt before extraction. In PowerShell compare `(Get-FileHash .\migrationguard-0.1.0.zip -Algorithm SHA256).Hash` with the ZIP entry. On Linux use `sha256sum migrationguard-0.1.0.zip`. Extract into a new folder and open a terminal there. Use Java 21 and Docker with Linux containers. Check that Docker reports a server and JAVA_HOME points to Java 21 if set. The first validation pulls images. Only run trusted SQL.

## Windows PowerShell

```powershell
java -version
docker version
java -jar .\lib\migrationguard-0.1.0.jar --version
.\bin\migrationguard.cmd validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations
$LASTEXITCODE
.\bin\migrationguard.cmd validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/rollback
$LASTEXITCODE
.\bin\migrationguard.cmd validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/rollback --format json --output report.json
$LASTEXITCODE
(Get-Content -Raw report.json | ConvertFrom-Json).migrations
```

## Linux shell

```sh
java -version
docker version
java -jar lib/migrationguard-0.1.0.jar --version
./bin/migrationguard validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations
echo $?
./bin/migrationguard validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/rollback
echo $?
./bin/migrationguard validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/rollback --format json --output report.json
echo $?
cat report.json
```

Expect 0, 1 and 1 in an interactive shell. SQLState `23502` means the first migration inserts NULL into the required employees.name column. Supply a name to fix it. The second file can create the same table because the first transaction rolled back. A failed file makes the overall result fail. Use a new JSON filename on every run. If your extractor lost the executable bit, run `chmod +x bin/migrationguard`. Native macOS Docker integration remains unverified.
