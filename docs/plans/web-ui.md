# Plan: Web Interface for Final Cut API

**PLAN ONLY document — preserved for later sessions. PR 1 is the only implemented slice so far.**

## Goal

Add a server-rendered web UI to the Final Cut API, served by the same `com.sun.net.httpserver` app. HTML for films list, film detail, and screenings list. No create/edit forms. GET forms for search/filters. External `style.css`. Content negotiation via `Accept`: no header or `*/*` → JSON; `text/html`-preferring → HTML. JSON responses byte-for-byte unchanged. CI runs checkstyle (warnings only) and publishes JaCoCo on every push to every branch.

## Constraint resolution (approved)

- Thymeleaf dependency in `pom.xml` — approved for this project (was a docs-task red line only).
- `.github/workflows/ci.yml` changes — approved.
- No Spring Boot; keep `handler → service → repository`; don't edit applied migrations.
- This is solo work: no layer owners, no required reviews. (See `CONTRIBUTING.md`.)

## PR order (corrected)

1. **Checkstyle + JaCoCo artifact in CI** (this PR — implemented)
2. Tests locking current JSON
3. Thymeleaf, negotiation, film list
4. Film detail
5. Screenings + navigation
6. HTML errors
7. README

## Format / negotiation rules (final)

- `Responses.send(exchange, data, view)` — one method, picks renderer from one registry; third format needs no handler changes.
- Each format takes its q from the most specific matching `Accept` range.
- q=0 excludes that format. Highest q wins; on a tie, exact match beats wildcard; then JSON wins.
- If nothing matches, return JSON (not 406).
- `Vary: Accept` on content-negotiated responses.
- JSON errors unchanged envelope; HTML errors mirror it.
- No header or `*/*` → JSON.

## Static CSS

- Loaded from the classpath, not `src/`.
- External `style.css`.

## Film detail (answered from code)

- `SqliteFilmRepository.findFilmById()` already loads genres via LEFT JOIN — no new repository method needed.
- `ScreeningRepository.findScreeningsByFilmId()` already exists — no new method needed.

## Open questions (for later sessions)

- Checkstyle config: google_checks-based at `config/checkstyle/checkstyle.xml` (warnings only).
- Template location/ownership when Thymeleaf templates are added.
- Whether HTML create/edit forms are ever wanted (currently out of scope).
