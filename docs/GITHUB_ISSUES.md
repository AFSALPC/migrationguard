# Proposed GitHub issues

These ten proposals remain local. No issues have been published.

## 1. Add a truncation example

**Problem** — SQLState 22001 has no standalone employee fixture.

**Expected behavior** — Show an oversized value without echoing it.

**Acceptance criteria** — Provide a varchar migration, a documented command and an assertion for 22001 and redaction.

**Labels** — examples, good first issue

**Difficulty** — Beginner

## 2. Explain cascading failures

**Problem** — A missing table can cause many later failures.

**Expected behavior** — Teach readers to identify the first failure.

**Acceptance criteria** — Show two dependent files, contrast default and fail-fast counts and verify both commands.

**Labels** — documentation, good first issue

**Difficulty** — Beginner

## 3. Test filenames containing spaces

**Problem** — Quoting in launcher examples is easy to get wrong.

**Expected behavior** — Exercise a checkout and report path with spaces.

**Acceptance criteria** — Add a portable smoke test that runs outside the checkout and checks exit codes 0 and 2.

**Labels** — test, good first issue

**Difficulty** — Beginner

## 4. Verify native launcher behavior

**Problem** — Git Bash cannot demonstrate native macOS behavior.

**Expected behavior** — Run lightweight wrapper checks on macOS and Windows.

**Acceptance criteria** — Check help, version, missing JAR and exit forwarding without Docker.

**Labels** — ci, portability

**Difficulty** — Intermediate

## 5. Document the JSON contract

**Problem** — Consumers cannot validate reports against a versioned schema.

**Expected behavior** — Publish a schema for SQL outcomes.

**Acceptance criteria** — Validate success, baseline failure, missing metadata and skipped entries against fixtures.

**Labels** — reporting

**Difficulty** — Intermediate

## 6. Measure large migration memory use

**Problem** — Preflight retains every SQL file.

**Expected behavior** — Measure memory on generated inputs.

**Acceptance criteria** — Record JVM options and peak heap for increasing file counts and large result sets.

**Labels** — performance

**Difficulty** — Intermediate

## 7. Exercise interrupted cleanup

**Problem** — Current checks cover ordinary exit paths.

**Expected behavior** — Measure cleanup after JVM termination on disposable CI.

**Acceptance criteria** — Use unique labels, verify bounded cleanup and leave unrelated resources untouched.

**Labels** — docker, testing

**Difficulty** — Advanced

## 8. Test session state across files

**Problem** — Scripts can leave changed settings on the connection.

**Expected behavior** — Define the intended lifetime of search_path and timezone changes.

**Acceptance criteria** — Test successful and rolled-back SET commands and document the resulting state.

**Labels** — postgresql

**Difficulty** — Intermediate

## 9. Inventory runtime license metadata

**Problem** — Some JARs omit their own license files.

**Expected behavior** — Give maintainers a complete dependency inventory.

**Acceptance criteria** — List coordinates, license sources and missing notices for each runtime dependency. Exclude test libraries.

**Labels** — build, release

**Difficulty** — Intermediate

## 10. Track image revisions in CI

**Problem** — Floating Alpine tags change over time.

**Expected behavior** — Make the tested image revision traceable.

**Acceptance criteria** — Record image digest and actual PostgreSQL version per CI job without environment variables or credentials.

**Labels** — ci, docker

**Difficulty** — Intermediate
