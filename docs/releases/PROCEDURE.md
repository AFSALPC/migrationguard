# Preparing approved v0.1.0 assets

This procedure only builds local files. No publish trigger or write token is required. Stop until maintainers approve the merge, resolve the [distribution review](../THIRD_PARTY_NOTICES.md), and separately authorize and create the tag. Check the tag's provenance and obtain the approved full commit ID independently. Use a clean clone on Linux with JDK 21, Docker, Bash, jq and zip. Check the matching commit's macOS build separately.

```bash
set -euo pipefail
: "${APPROVED_SHA:?Provide the reviewed full commit ID}"
test -z "$(git status --porcelain)"
git fetch origin refs/tags/v0.1.0:refs/tags/v0.1.0
test "$(git rev-parse 'refs/tags/v0.1.0^{commit}')" = "$APPROVED_SHA"
git switch --detach "$APPROVED_SHA"
./mvnw --version
reports=$(mktemp -d)
echo "Review all four sets of results in $reports"
for pg in 15 17 18 16; do
  ./mvnw -B -ntp clean verify -Dtest.postgres.major="$pg"
  mkdir -p "$reports/$pg"
  cp -r target/surefire-reports target/failsafe-reports target/site/jacoco "$reports/$pg/"
done
mkdir target/assets
cp target/migrationguard.jar LICENSE docs/THIRD_PARTY_NOTICES.md target/assets/
cli=(java -jar target/assets/migrationguard.jar)
"${cli[@]}" --help
test "$("${cli[@]}" --version)" = 'MigrationGuard v0.1.0'
for pg in 15 16 17 18; do
  args=(validate --postgres-version "$pg" --baseline examples/baseline/schema.sql --migrations)
  "${cli[@]}" "${args[@]}" examples/valid-migrations
  code=0
  "${cli[@]}" "${args[@]}" examples/invalid-migrations/rollback --format json > "target/rollback-$pg.json" || code=$?
  test "$code" = 1
  jq -e '.failed == 1 and .passed == 1 and .migrations[0].sqlState == "23502" and .migrations[1].status == "PASSED"' "target/rollback-$pg.json"
done
cd target/assets
jar xf migrationguard.jar META-INF/LICENSE META-INF/NOTICE META-INF/licenses META-INF/third-party META-INF/upstream META-INF/THIRD_PARTY_NOTICES.md
cmp LICENSE META-INF/LICENSE
cmp THIRD_PARTY_NOTICES.md META-INF/THIRD_PARTY_NOTICES.md
test -s META-INF/NOTICE
test -s META-INF/upstream/logback.txt
test "$(find META-INF/third-party -name FastDoubleParser-LICENSE | wc -l)" -eq 2
zip -qr migrationguard-notices.zip LICENSE THIRD_PARTY_NOTICES.md META-INF
sha256sum migrationguard.jar > migrationguard.jar.sha256
sha256sum migrationguard-notices.zip > migrationguard-notices.zip.sha256
sha256sum --check *.sha256
```

Confirm no project containers remain. Review the four asset files (JAR, notices ZIP and both sidecars) and retain their digests with the tag and commit. Test this exact JAR on Windows and macOS. Obtain separate publication approval for the reviewed files and [notes](v0.1.0.md). After publication compare downloaded assets to the retained digests before announcing. A new build needs fresh verification.
