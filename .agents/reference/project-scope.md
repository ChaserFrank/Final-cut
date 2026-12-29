# Project Scope — Final Cut (Marquee)

Distinguishes existing functionality, planned work, non-goals, and unresolved questions.
Grounded in `README.md`, `CONTRIBUTING.md`, `docs/`, `pom.xml`, and source.

## Existing functionality (implemented)

- Film catalogue API: list (paginated), search by title/year/genre/genre_id, create, read full detail, update (genres replaced), delete (cascade to screenings and film_genres), assign/remove genres
- Genre API: list (plain JSON array), create, read, rename, delete (removed from all films)
- Screening API: list (paginated), filter by film_id/venue/date, create, read, update, delete
- Pagination: `page` (default 1), `per_page` (default 10, max 100); one filter at a time; page past end = empty list
- Validation rules (film title 1–255 not blank, year ≥1888, description ≤5000, genre name required ≤100 unique, screening venue required ≤255, screening_time ISO-8601 UTC ending in `Z`)
- Single error envelope: `{"error": {"code", "message", "details"}}`
- Server-owned IDs and `created_at`; snake_case field names
- Structured JSON logging to `marquee.log` (append-only, one JSON object per line) and SQLite `log_events` table; `logging.failure` to stderr on sink failure; sensitive fields redacted; exception messages not logged
- Numbered SQL migrations with `schema_migrations` history; baseline + 005 screening_room column; `IF NOT EXISTS` baseline; do not edit applied migrations
- Optional seed data via `DatabaseInitializer.seed()` (opt-in, not automatic on startup); idempotent `seed.sql`
- Configuration via env vars or system properties: `PORT`/`marquee.port`, `MARQUEE_DB_PATH`/`marquee.db.path`, `MARQUEE_LOG_PATH`/`marquee.log.path`
- Runnable shaded JAR: `java -jar target/marquee.jar` (main class `com.marquee.Main`)
- Tests: JUnit 5, Surefire; temp SQLite DBs and ephemeral ports; `ApiIntegrationTest` + `LoggingIntegrationTest` start the real server; JaCoCo report at `target/site/jacoco/index.html`
- CI: GitHub Actions, Temurin Java 21, `mvn -B clean verify` on push/PR to main/workflow_dispatch; Surefire reports + runnable JAR as artifacts

## In progress (approved, not yet implemented)

- Thymeleaf browser UI — **approved for this project**; server-rendered pages (films list, film detail, screenings list) served by the same app; content negotiation via `Accept` header; external `style.css` loaded from the classpath. No create/edit forms.
- Screening-room selection exposed to HTTP API clients (migration 005 adds the column with default `Main Hall`; API exposure is a separate application-layer enhancement)
- Room selection UI / API for screening rooms

## Non-goals

- No web framework (Spring Boot, Jackson as web layer, etc.); the project deliberately uses `com.sun.net.httpserver` + Gson
- No ORM; handwritten JDBC parameterized SQL
- No automatic seeding on startup
- No deployment target or production deployment in CI (CI builds and tests only)
- No request bodies logged; no query strings in logged request paths

## Unresolved questions

- Whether ClickUp was kept up to date throughout Final Cut and whether agreed milestones were met on schedule (see `docs/retrospective.md`)
- Whether the team will adopt a deployment target and secure credentials (ADR 0002: CI defines build/test, not deployment)
- The screening-room API exposure and UI are separate enhancements with no scheduled owner/date
