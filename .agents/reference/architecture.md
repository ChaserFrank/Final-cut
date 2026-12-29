# Architecture — Final Cut (Marquee)

Describes the **verified current** architecture, not a proposed replacement.

## Overview

```
handler  ->  service  ->  repository  ->  SQLite
(HTTP)       (rules)       (SQL)
```

Each layer only calls the one below it. No framework, no Spring Boot.

## Packages (`src/main/java/com/marquee/`)

| Package | Responsibility | Owner (CONTRIBUTING) |
|---|---|---|
| `handler/` | HTTP in/out: parse requests, write responses, error envelope | Fidel Shikokoti |
| `service/` | Validation and business rules; no HTTP types, no SQL | Jackson Macharia |
| `repository/` | Handwritten parameterized SQL; no business decisions, no HTTP types | Francis Kimani (lead) |
| `model/` | Shared data types (`Film`, `Genre`, `Screening`, `Page`, `LogEntry`) | Francis Kimani (lead) |
| `http/` | Router, JSON parsing (`Json`), error envelope (`ApiException`, `Responses`) | Francis Kimani (lead) |
| `db/` | Connection, transaction, migration bootstrap | Francis Kimani (lead) |
| `logging/` | Structured JSON event logger (file + database) | Francis Kimani (lead) |

Each package has a `package-info.java` describing its role.

## Key classes

**HTTP layer**
- `Main` — composition root; wires dependencies and starts `com.sun.net.httpserver.HttpServer` on `PORT` (default `8080`)
- `Router` — explicit root context; dynamic segments use `{name}`; distinguishes unknown route (404) from unsupported method (405)
- `RequestLoggingHandler` — logs method, raw path, status, elapsed ms per request (no request body)
- `FilmHandler`, `GenreHandler`, `ScreeningHandler` — route registration and HTTP mapping
- `Json` — Gson-based parsing/serialization
- `Responses`, `ApiException` — single error envelope `{"error": {"code", "message", "details"}}`

**Service layer**
- `FilmService`, `GenreService`, `ScreeningService` — validation and business rules; receive the logger

**Repository layer**
- `SqliteFilmRepository`, `SqliteGenreRepository`, `SqliteScreeningRepository`, `SqliteLogRepository` — JDBC, parameterized SQL, `PRAGMA foreign_keys = ON`
- `TransactionManager` — atomic multi-table writes (film create/update/delete, genre deletion with cascades)
- `ConnectionProvider`, `DatabaseManager`, `DatabaseInitializer`, `MigrationRunner` — connection, schema, migrations

**Logging layer**
- `AppLoggerImpl` — structured JSON lines to file (`marquee.log`) and SQLite `log_events` table; sensitive fields redacted
- `AppLogger`, `AppLog` — logger interface and installed/upgradeable instance
- `LoggingConfig` — SLF4J init

## Data flow

1. `HttpServer` → `RequestLoggingHandler` → `Router`
2. `Router` dispatches to the appropriate `*Handler`
3. Handler parses HTTP, calls `*Service`, writes the response/envelope
4. Service validates, decides, calls `*Repository`, receives/logs domain events
5. Repository runs parameterized SQL via `TransactionManager`, commits to SQLite

## Migrations

Numbered SQL files under `src/main/resources/migrations/`, listed in `migration-list.txt`, applied in ascending order. Each applied filename is recorded in `schema_migrations` in the same transaction. Applied migrations must not be edited. See ADR 0001.
