# ADR 0004: Keep JUnit 5 for automated tests


## Context

The project already uses JUnit 5 for unit, repository, database, and HTTP integration tests. Final Cut adds migration and security regressions that must run locally and in CI.

## Decision

Continue using JUnit Jupiter with Maven Surefire. Use temporary SQLite databases for repository and migration tests, and start the real HTTP server on an ephemeral port for API integration tests.

## Alternatives considered

- Change test framework: no current gap justifies replacing a working, familiar framework.
- Depend only on manual curl checks: cannot reliably protect regressions or run as a merge gate.

## Consequences

New repository changes can be checked at the layer where they belong and critical behavior can also be exercised end to end. `mvn clean verify` is the shared local and CI command. Tests must isolate files and ports so parallel or repeated runs do not share state.
