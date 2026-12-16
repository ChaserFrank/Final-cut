-- Baseline migration 4: scheduled screenings.
CREATE TABLE IF NOT EXISTS screenings (
    screening_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    film_id        INTEGER NOT NULL REFERENCES films(film_id) ON DELETE CASCADE,
    venue          TEXT    NOT NULL,
    screening_time TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_screenings_film
    ON screenings(film_id);
CREATE INDEX IF NOT EXISTS idx_screenings_venue
    ON screenings(venue);
CREATE INDEX IF NOT EXISTS idx_screenings_time
    ON screenings(screening_time);
