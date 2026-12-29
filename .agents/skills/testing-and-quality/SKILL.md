---
name: testing-and-quality
description: Run tests, JaCoCo coverage, and add tests with code changes, grounded in Final Cut's JUnit 5 / Surefire setup.
---

# Skill: Testing and Quality

## Purpose
Ensure changes to Final Cut are covered by tests and pass the shared verification command.

## Grounding rule
Ground every claim in `pom.xml`, `README.md`, `CONTRIBUTING.md`, `docs/`, CI config, and source. Do not invent project facts.

## Verified test setup (from `pom.xml`, `README.md`, CI)

- **Framework:** JUnit 5 (JUnit Jupiter `5.10.2`, test scope)
- **Runner:** Maven Surefire (`3.2.5`)
- **Coverage:** JaCoCo (`0.8.14`), report at `target/site/jacoco/index.html`
- **Build:** `mvn -B clean verify` (local and CI)
- **CI:** GitHub Actions, Temurin Java 21, `mvn -B clean verify` on push / PR to main / workflow_dispatch
- **Isolation:** tests use temporary SQLite databases and ephemeral ports; never touch the developer's `marquee.db`

## Commands

```bash
# Everything + coverage
mvn -B clean verify

# One test class
mvn -B test -Dtest=com.marquee.handler.ApiIntegrationTest

# The logger tests
mvn -B test -Dtest=AppLoggerImplTest
```

## Where tests live (`src/test/java/com/marquee/`)

| Area | Packages |
|---|---|
| Models | `model/` |
| Services | `service/` (with in-memory fake repositories; assert log events emitted) |
| Repositories / database | `repository/`, `db/` (real SQLite in temp dir: parameter binding, constraints, atomic cascades, migrations incl. upgrade with existing data) |
| Logging | `logging/` (line format, redaction, escaping, sinks, failure paths, concurrency) |
| HTTP | `handler/` — `ApiIntegrationTest`, `LoggingIntegrationTest` start the real server; `RouterTest`, `RequestsTest`, `ResponsesTest`, etc. |

## Rule: add tests with code changes
Every new or changed behavior must have tests at the layer where it belongs, plus end-to-end coverage where appropriate. Review the JaCoCo report for uncovered paths after changes.

## Definition of done (quality)
- [ ] `mvn -B verify` passes
- [ ] New/changed code has unit tests at the right layer
- [ ] JaCoCo coverage reviewed for new/changed paths
- [ ] Error cases return correct status code and single envelope
- [ ] `docs/api.md` and test collection updated (if endpoints changed)
