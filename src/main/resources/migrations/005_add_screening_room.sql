-- Evolution migration 5: record the room assigned to each screening.
-- Existing screenings receive the default. New rows can use the same default until
-- room assignment is exposed through the application API.
ALTER TABLE screenings
    ADD COLUMN screening_room TEXT NOT NULL DEFAULT 'Main Hall';
