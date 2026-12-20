# Changelog

This project follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and intends to use [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.1.0](docs/releases/v0.1.0.md) — 2026-12-20

Initial source-only release. Build the CLI locally with the Maven Wrapper.

### Added

- macOS wrapper, unit, packaging and CLI checks alongside the Ubuntu database matrix.
- Runtime and test dependency inventory with supplemental upstream license files.
- Java 21 CLI with numeric migration discovery and UTF-8 baseline support.
- Disposable PostgreSQL validation with a dedicated login, file transactions and timeouts.
- Plain text and JSON reports with SQLState suggestions, durations and automation-friendly exit codes.
- Employee management examples, Maven Wrapper, unit and PostgreSQL tests, verification workflow and coverage gate.
- PostgreSQL 15–18 CI matrix, packaged rollback checks and a working-hours CHECK constraint example.
- Windows and Unix launchers for the built JAR.
- CI produces and verifies a SHA-256 sidecar for the executable JAR.

### Fixed

- Reject symbolic links at SQL file paths and prevent identifier aliases from masking transaction boundaries.
- Test deferred foreign key failures at commit and verify the next file sees only committed data.
- Reject explicit transaction commands and duplicate baseline inputs before database startup.
- Return exit 2 when the report cannot be written to stdout.
- Embed the project license and preserve available per-dependency license and notice files in the executable JAR.
