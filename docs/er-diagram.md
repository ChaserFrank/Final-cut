
# Entity Relationship Diagram

The diagram below represents the current SQLite schema. It includes application data tables
and the logging and migration-history tables created by the application. `schema_migrations`
is specific to the current in-project migration runner; it will be replaced by Flyway's
history table if the team adopts Flyway.

```mermaid
erDiagram
    FILMS ||--o{ FILM_GENRES : has
    GENRES ||--o{ FILM_GENRES : classifies
    FILMS ||--o{ SCREENINGS : has

    FILMS {
        INTEGER film_id PK "AUTOINCREMENT"
        TEXT title "NOT NULL"
        INTEGER year "NOT NULL, CHECK year > 0"
        TEXT description "NULLABLE"
        TEXT created_at "NOT NULL, DEFAULT current UTC timestamp"
    }

    GENRES {
        INTEGER genre_id PK "AUTOINCREMENT"
        TEXT name UK "NOT NULL"
    }

    FILM_GENRES {
        INTEGER film_id PK, FK "NOT NULL, ON DELETE CASCADE"
        INTEGER genre_id PK, FK "NOT NULL, ON DELETE CASCADE"
    }

    SCREENINGS {
        INTEGER screening_id PK "AUTOINCREMENT"
        INTEGER film_id FK "NOT NULL, ON DELETE CASCADE"
        TEXT venue "NOT NULL"
        TEXT screening_time "NOT NULL"
        TEXT screening_room "NOT NULL, DEFAULT 'Main Hall'"
    }

    LOG_EVENTS {
        INTEGER id PK "AUTOINCREMENT"
        TEXT occurred_at "NOT NULL"
        TEXT level "NOT NULL"
        TEXT event "NOT NULL"
        TEXT context_json "NOT NULL"
        INTEGER user_id "NULLABLE"
    }

    SCHEMA_MIGRATIONS {
        TEXT version PK "Applied migration filename"
        TEXT applied_at "NOT NULL, DEFAULT current UTC timestamp"
    }
```

## Relationships

- **Films and Genres:** Many-to-many relationship implemented through the `film_genres` junction table.
- **Films and Screenings:** One-to-many relationship. A film can have multiple screenings, while each screening belongs to one film.

## Database Constraints

- All primary keys use SQLite `INTEGER PRIMARY KEY AUTOINCREMENT`.
- Genre names must be unique.
- Film years must be greater than zero.
- Required columns are declared `NOT NULL`.
- Deleting a film cascades to its associated genre links and screenings.
- Deleting a genre cascades to its associated film links.
- Foreign-key enforcement is enabled on every database connection.
- Each screening has a required room value; existing rows default to `Main Hall`.
- `log_events` stores structured event context as JSON text; `user_id` is nullable.
- `schema_migrations` records applied migration filenames and application timestamps.

## Indexes

The schema defines the following indexes:

| Index | Table | Column | Purpose |
|---|---|---|---|
| `idx_film_genres_genre` | `film_genres` | `genre_id` | Speeds up genre filtering and cascading deletions |
| `idx_screenings_film` | `screenings` | `film_id` | Speeds up film-based screening queries |
| `idx_screenings_venue` | `screenings` | `venue` | Speeds up venue filtering |
| `idx_screenings_time` | `screenings` | `screening_time` | Speeds up screening-time queries |
| `idx_log_events_occurred_at` | `log_events` | `occurred_at` | Speeds up time-ordered log queries |
