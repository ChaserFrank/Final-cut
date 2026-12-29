# Engineering Decisions — Final Cut (Marquee)

Indexes and summarizes existing ADRs and design decisions **without changing their historical meaning**.
Source: `docs/adr/`, `docs/design-decisions.md`, `README.md`, `CONTRIBUTING.md`.

## ADR index

| ADR | Title | Summary | Location |
|---|---|---|---|
| 0001 | Version the SQLite schema with SQL migrations | Numbered SQL migrations in `migration-list.txt`, applied ascending; each applied filename recorded in `schema_migrations` in the same transaction. Baseline uses `IF NOT EXISTS`; applied migrations must not be edited. | `docs/adr/0001-versioned-sql-migrations.md` |
| 0002 | Run CI with GitHub Actions | Temurin Java 21 + `mvn -B clean verify` on push, PR to main, and manual dispatch; Surefire reports and runnable JAR as artifacts. CI is build/test only — no deployment target. | `docs/adr/0002-ci-platform.md` |
| 0003 | Emit structured request logs as JSON | HTTP logging wrapper records method, raw path, status, elapsed ms per request as structured JSON context; request bodies never logged; detailed exceptions server-side only. | `docs/adr/0003-structured-request-logging.md` |
| 0004 | Keep JUnit 5 for automated tests | JUnit Jupiter + Maven Surefire; temp SQLite for repo/migration tests; real server on ephemeral port for API integration tests. `mvn clean verify` is the shared local/CI command. | `docs/adr/0004-junit-test-framework.md` |

## Design decision summaries (from `docs/design-decisions.md`)

| Topic | Decision | Why |
|---|---|---|
| Endpoint structure | One explicit router over a root JDK HTTP context; dynamic segments use `{name}` | Distinguishes unknown route (404) from unsupported method (405) without a framework. |
| Error format | One envelope: `error.code`, `error.message`, optional `error.details` | One error parser for clients; validation details available without changing other responses. |
| Exception mapping | Validation → 400; typed missing-resource → 404; duplicate genre → 409; unexpected failures → 500 | Status translation at the HTTP boundary; services throw domain/repository exceptions, not responses. |
| Default page size | `per_page` defaults to 10, capped at 100 | Predictable, bounded page sizes. |
| Timestamps | ISO-8601 UTC strings in TEXT columns | Stable, sortable, timezone-explicit. |
| Empty database startup | `initialize()` creates schema/logging tables only; fixtures opt-in via `seed()` | Startup/production never insert demo data implicitly; tests seed only when needed. |
| Screening filter semantics | `GET /screenings?film_id={id}` returns empty page for any valid ID with no screenings | Collection query, not a resource request; cascade deletion leaves no matches. |
| SQL input handling | All request-derived values bound via `PreparedStatement`; dynamic SQL fragments are fixed constants | SQLite parses user values as data, not executable SQL. |
| Multi-table writes | `TransactionManager` for related writes (film create/update/delete, genre deletion with cascades) | All related rows change, or none do. |
| Schema evolution | Ordered migration files + `schema_migrations` history; each migration + version record commit together | Environments advance from known versions; failed migrations retryable. |
| Fifth migration | Add `screening_room` with default `Main Hall` | Existing screenings remain valid while gaining a room attribute. |
| CI platform | GitHub Actions runs `mvn -B clean verify` on pushes/PRs | Same automatic build/test gate for contributors and reviewers. |

## Logging — current behaviour vs ADR 0003 historical note

**ADR 0003 (preserved as historical documentation):** states that "the current console and file sinks still render pipe-delimited text, so JSON-lines output in those sinks remains outstanding." This describes an older implementation state.

**Current behaviour (verified in source and README):**
- Normal events are written as structured JSON lines to the log file (`marquee.log`) and the SQLite `log_events` table.
- Normal event console logging was deliberately removed in commit `df07975` because it was considered inefficient.
- Failure events (`logging.failure`) can still be reported to `stderr`; logging never breaks a request.
- Sensitive fields (`password`, `password_hash`, etc.) are redacted; exception messages are not logged.

Do not reintroduce normal console logging and do not rewrite existing ADRs. The historical note in ADR 0003 remains as-is.
