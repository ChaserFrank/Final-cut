---
name: repo-orientation
description: Orient an agent to the Final Cut (Marquee) repository, covering stack, structure, conventions, and where to ground project-specific claims.
---

# Skill: Repository Orientation

## Purpose
Give an agent a accurate, source-grounded understanding of the Final Cut (Marquee) repository before it makes claims or writes code.

## Verified stack (grounded in `pom.xml`, `README.md`, source)

- **Java 21**, Maven (`maven.compiler.release=21`)
- Custom HTTP server using `com.sun.net.httpserver` — **not Spring Boot, no web framework**
- SQLite via JDBC, handwritten parameterized SQL (no ORM)
- Gson for JSON (`com.google.code.gson:gson:2.11.0`)
- JUnit 5 (`junit-jupiter:5.10.2`, test scope), Surefire, JaCoCo, Maven Shade (runnable `target/marquee.jar`, main class `com.marquee.Main`)

## Architecture (grounded in source + `CONTRIBUTING.md`)

```
handler  ->  service  ->  repository  ->  SQLite
(HTTP)       (rules)       (SQL)
```

Each layer only calls the one below it. Ownership (`CONTRIBUTING.md`):
- `com.marquee.handler` — Fidel Shikokoti
- `com.marquee.service` — Jackson Macharia
- `com.marquee.repository` — Francis Kimani (project lead)
- Shared plumbing (`model`, `http`, `db`, build, CI) — Francis Kimani (lead); anyone may change via PR

## Where to ground every claim

| Artifact | What it tells you |
|---|---|
| `pom.xml` | Java 21, dependencies (SQLite, Gson, JUnit 5, SLF4J/logback), plugins (compiler, surefire, jacoco, shade) |
| `README.md` | Getting started, config, API overview, logging, testing, architecture, docs links, team |
| `CONTRIBUTING.md` | Layer ownership, workflow, branch names, commit format, PR rules, code rules, definition of done |
| `src/main/java/com/marquee/` | Actual packages: handler, service, repository, model, http, db, logging |
| `src/main/resources/migrations/` | Numbered SQL migrations + `migration-list.txt` |
| `docs/` | `api.md`, `openapi.yaml`, `design-decisions.md`, `er-diagram.md`, `adr/`, `retrospective.md` |
| `.github/workflows/ci.yml` | Java 21, `mvn -B clean verify`, artifacts |
| `api-tests/README.md` | API test collection checklist |

## Conventions to enforce
- All errors use the single envelope: `{"error": {"code", "message", "details"}}`
- Hand-written SQL with parameterized queries only; never concatenate user input
- Every connection runs `PRAGMA foreign_keys = ON`
- Server-owned IDs and `created_at`; snake_case field names
- One filter at a time on list endpoints; pagination `page`/`per_page` (default 10, max 100)

## Logging (current behaviour)
- Normal events → log file (`marquee.log`, override `MARQUEE_LOG_PATH`) + SQLite `log_events` table
- Normal event console logging removed (commit `df07975`, inefficient)
- Failure events (`logging.failure`) → `stderr`; logging never breaks a request

## What NOT to claim
- Do not claim Spring Boot, Jackson as web layer, an ORM, auto-seeding on startup, a Thymeleaf browser UI (planned, not existing), or a deployment target.
