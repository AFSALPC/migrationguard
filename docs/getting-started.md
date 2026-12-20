# First validation

[Build the JAR](installation.md), then try a migration without a baseline. Run the setup once in the repository root after packaging. Maven clean removes these temporary examples.

PowerShell

```powershell
New-Item -ItemType Directory -Path target/demo
'CREATE TABLE tickets (id integer PRIMARY KEY);' | Set-Content -Encoding utf8 target/demo/V1__tickets.sql
java -jar target/migrationguard.jar validate --migrations target/demo
$LASTEXITCODE
```

Linux or macOS

```sh
mkdir target/demo
printf '%s\n' 'CREATE TABLE tickets (id integer PRIMARY KEY);' > target/demo/V1__tickets.sql
java -jar target/migrationguard.jar validate --migrations target/demo
echo $?
```

Expect one pass and exit `0`. A second run also starts empty.

## Add a baseline

```sh
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/valid-migrations --verbose
java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/invalid-migrations/foreign-key --format json
```

The first command applies three files. The second run starts from the same baseline in a new container. Its assignment references a nonexistent department, producing `23503` and exit `1`. Check `constraint` when available, correct the input fixture or insertion order, and rerun.

For a real project, supply a schema-only baseline plus synthetic data that exercises the new constraints. Keep the baseline outside the migration directory. Review [all scenarios](../examples/README.md) and the [CLI](cli-reference.md).
