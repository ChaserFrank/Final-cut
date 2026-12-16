# ADR 0001: Version the SQLite schema with SQL migrations

## Context

The original application created tables from one startup schema script. That script described the current layout but did not record which changes a database had already received. Deployments therefore had no reliable way to move from one schema version to another.

## Decision

Use an in-project migration runner. Numbered SQL files are listed in `src/main/resources/migrations/migration-list.txt` and applied in ascending order. The runner records each applied filename in `schema_migrations`. Each SQL migration and its history row commit in the same transaction. The four baseline migrations recreate the original catalogue schema. Migration 005 adds a non-null `screening_room` field with the default `Main Hall`, so existing screenings remain valid.

## Alternatives considered

- Continue running `schema.sql` at startup: simple, but provides no applied-version history or controlled upgrade sequence.
- Adopt a migration library: reduces custom code, but adds a dependency and hides some of the transaction/versioning mechanics this learning project is meant to demonstrate.

## Consequences

Fresh databases receive the baseline and evolution migrations automatically. Existing databases with the old tables can be adopted because baseline migrations use `IF NOT EXISTS`; the evolution migration then adds the new column. New schema changes must be appended as a new numbered migration. Applied migrations must not be edited. The room is stored with a default at this stage; exposing room selection to API clients is a separate application-layer enhancement.
