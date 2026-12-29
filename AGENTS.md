# AGENTS.md - Final Cut (Marquee)

Universal rules, boundaries, and workflow for agents working in this repository.
Project-specific details live under `.agents/` (skills, reference docs, templates).

## Stack (verified)

- Java 21, Maven (`maven.compiler.release=21`)
- Custom HTTP server using `com.sun.net.httpserver` — **not Spring Boot, no web framework**
- SQLite via JDBC, handwritten parameterized SQL (no ORM)
- Gson for JSON, JUnit 5, Surefire, JaCoCo, Maven Shade (runnable `target/marquee.jar`)

## Architecture (verified)

```
handler  ->  service  ->  repository  ->  SQLite
(HTTP)       (rules)       (SQL)
```

Each layer only calls the one below it. This is solo work: no layer ownership and no required reviews.

## Boundaries (do not cross)

- Do not modify application source, tests, or existing project documentation outside the approved web-UI scope. Build files (`pom.xml`) and CI may be changed for the web-UI project (Thymeleaf dependency, checkstyle, coverage report).
- No commits, pushes, merges, deployments, or destructive operations.
- All errors use the single envelope: `{"error": {"code", "message", "details"}}`.
- Hand-written SQL with parameterized queries only; never concatenate user input.
- Every connection runs `PRAGMA foreign_keys = ON`.

## Workflow

1. Inspect the actual repository (`source`, `pom.xml`, `README.md`, `CONTRIBUTING.md`, `docs/`, CI config) before making claims.
2. Branch from up-to-date `main`: `git checkout -b feat/<topic>`.
3. Commit small: `<type>: <imperative summary>` (≤72 chars). Types: feat, fix, docs, test, refactor, chore.
4. Push, open a PR into `main`, get ≥1 approving review + green CI, squash-merge.
5. `mvn -B clean verify` is the shared local and CI command (GitHub Actions, Java 21/Temurin). CI also runs checkstyle (`config/checkstyle/checkstyle.xml`, google_checks, warnings only — no build failure) and publishes the JaCoCo coverage report on every push.
6. New or changed endpoints update `docs/api.md` and the test collection in the same PR.

## Logging (current behaviour)

- Normal events go to the log file (`marquee.log`, override `MARQUEE_LOG_PATH`) and the SQLite `log_events` table.
- Normal event console logging was deliberately removed (commit `df07975`, considered inefficient).
- Failure events (`logging.failure`) can still be reported to `stderr`; logging never breaks a request.
- ADR 0003 contains an older implementation-status note; it is preserved as historical documentation.

## Where to find project guidance

- `.agents/README.md` — index of all agent-instruction files
- `.agents/skills/` — per-task skills (repo-orientation, feature-implementation, testing-and-quality, code-review, documentation)
- `.agents/reference/` — architecture, engineering-decisions, project-scope
- `.agents/templates/` — implementation-plan, task-report, code-review-report
