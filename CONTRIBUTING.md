# Contributing to MigrationGuard

Start with the [code of conduct](CODE_OF_CONDUCT.md), [development guide](docs/development.md) and [proposed issues](docs/GITHUB_ISSUES.md).

## Set up a branch

Fork [AFSALPC/migrationguard](https://github.com/AFSALPC/migrationguard) on GitHub. Replace YOUR-USERNAME in the clone URL with your account.

```sh
git clone https://github.com/YOUR-USERNAME/migrationguard.git
cd migrationguard
git remote add upstream https://github.com/AFSALPC/migrationguard.git
git switch -c fix/describe-the-change
```

Use `feature/`, `fix/`, `docs/` or `test/` plus a short topic. Start from current main unless a maintainer identifies a different base. Select JDK 21 and start Docker with Linux containers.

## Make and verify a change

- Follow `.editorconfig`, use descriptive English identifiers and keep related changes together.
- Prefer immutable records and focused classes with explicit dependencies. Keep database and CLI responsibilities separate.
- Add unit tests for pure logic. Reproduce database behavior with real disposable PostgreSQL in `*IT.java`. Use synthetic fixtures.
- Update CLI help, examples, documentation and the Unreleased changelog when behavior changes.
- Run `./mvnw clean test` and `./mvnw clean verify`. On PowerShell use `.\mvnw.cmd clean test` and `.\mvnw.cmd clean verify`. Verify the packaged CLI when changing runtime behavior.

## Submit a pull request

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/), for example `fix: preserve SQLState after rollback`. Push your topic branch to your fork and open a pull request against the agreed base. Explain the problem, include a small reproduction, list test results and disclose unverified checks. Keep unrelated formatting changes separate.

Use the bug report form for incorrect behavior and the feature request form for new workflows. Include versions, expected and actual behavior and a minimal sanitized SQL example. Report vulnerabilities privately via [SECURITY.md](SECURITY.md).
