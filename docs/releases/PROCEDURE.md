# Source release and internal packaging checks

For v0.1.0, review the tracked files and both GitHub source archives against the verified main commit. Confirm the Apache license, Wrapper NOTICE, source attribution and absence of secrets or packaged dependencies. After approval and passing CI, create a new annotated tag at that commit and verify its remote target. Publish only the [release notes](v0.1.0.md) with GitHub's automatic source archives. Leave the uploaded asset list empty. Build the downloaded source using the [installation guide](../installation.md).

## Separate binary rehearsal

The following steps are for local verification only. No binary distribution is approved for this release.

This procedure only builds local files. No publish trigger or write token is required. Stop until maintainers approve the merge, resolve the [distribution review](../THIRD_PARTY_NOTICES.md), and separately authorize and create the tag. Check the tag's provenance and obtain the approved full commit ID independently. Use a clean clone on Linux with JDK 21, Docker, Bash, jq, unzip and Python 3.10+. Check the matching commit's macOS build separately.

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
python3 scripts/package_release.py
(cd target/assets && sha256sum --check SHA256SUMS.txt && sha256sum --check migrationguard-0.1.0.jar.sha256)
unzip -t target/assets/migrationguard-0.1.0-notices.zip
dest=$(mktemp -d)/"MigrationGuard candidate"
unzip -q target/assets/migrationguard-0.1.0.zip -d "$dest"
cmp target/assets/migrationguard-0.1.0.jar "$dest/lib/migrationguard-0.1.0.jar"
cd "$dest"
cli=(./bin/migrationguard)
"${cli[@]}" --help
test "$("${cli[@]}" --version)" = 'MigrationGuard v0.1.0'
for pg in 15 16 17 18; do
  args=(validate --postgres-version "$pg" --baseline examples/baseline/schema.sql --migrations)
  "${cli[@]}" "${args[@]}" examples/valid-migrations
  code=0
  "${cli[@]}" "${args[@]}" examples/invalid-migrations/rollback --format json > "rollback-$pg.json" || code=$?
  test "$code" = 1
  jq -e '.failed == 1 and .passed == 1 and .migrations[0].sqlState == "23502" and .migrations[1].status == "PASSED"' "rollback-$pg.json"
done
```

Review all six files under `target/assets/` including SHA256SUMS.txt. Confirm cleanup and retain verified digests with the commit and tag. Repeat the [distribution walkthrough](QUICKSTART.md) on Windows and macOS. Obtain separate approval for publication of the exact reviewed assets and [notes](v0.1.0.md). Compare downloads with retained hashes before announcing.

## SBOM and local rehearsal

Without a tag, run `./mvnw clean verify` and `python3 scripts/package_release.py` from the candidate checkout. PowerShell equivalents are `.\mvnw.cmd clean verify` and `python scripts/package_release.py`. Use a fresh build for each attempt. Packaging refuses to overwrite an existing assets folder.

The pinned [CycloneDX Maven plugin](https://github.com/CycloneDX/cyclonedx-maven-plugin) runs makeBom during verify and validates the JSON. Review any validation warnings. The candidate was also checked against the [1.6 schema](https://cyclonedx.org/schema/bom-1.6.schema.json) with its SPDX reference. The packaging script compares the Maven coordinates against the runtime table in [third-party notices](../THIRD_PARTY_NOTICES.md). It copies the original JAR without repacking it. The SBOM covers 23 runtime components and excludes 13 test-only components. It does not enumerate every nested library, native component, build plugin or container image. It cannot establish security or license compliance.

See [build comparisons](../REPRODUCIBLE_BUILDS.md) and the [decision checklist](v0.1.0-readiness.md).
