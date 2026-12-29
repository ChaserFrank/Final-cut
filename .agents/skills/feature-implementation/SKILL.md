---
name: feature-implementation
description: Implement a feature end-to-end through handler → service → repository, respecting ownership, layering, and project conventions.
---

# Skill: Feature Implementation

## Purpose
Guide an agent through adding a feature to Final Cut without violating architecture or ownership boundaries.

## Grounding rule
Ground every claim in `source`, `pom.xml`, `README.md`, `CONTRIBUTING.md`, `docs/`, ADRs, and CI configuration. Do not invent project facts.

## Prerequisites (read first)
- `CONTRIBUTING.md` — layer ownership and workflow
- `docs/design-decisions.md` — why decisions were made
- `.agents/reference/architecture.md` — current architecture
- `.agents/reference/project-scope.md` — what's existing vs planned vs non-goals

## Step-by-step

1. **Pick an issue/task** and assign yourself. Branch from up-to-date `main`:
   `git checkout -b feat/<topic>`

2. **Agree layer contracts first.** Because each layer only calls the one below it, agree on method signatures between handler → service → repository and write them in the PR/issue before implementing.

3. **Respect ownership** (`CONTRIBUTING.md`):
   - `com.marquee.handler` — Fidel Shikokoti
   - `com.marquee.service` — Jackson Macharia
   - `com.marquee.repository` — Francis Kimani (lead)
   - Request a review from a layer's owner before touching their layer.

4. **Implement by layer:**
   - **Repository:** handwritten parameterized SQL (`PreparedStatement`), `PRAGMA foreign_keys = ON`, no business decisions, no HTTP types
   - **Service:** validation and business rules only, no HTTP types, no SQL
   - **Handler:** parse HTTP and write HTTP only, no business rules, no SQL
   - Errors use the single envelope: `{"error": {"code", "message", "details"}}`

5. **Schema changes (if any):** add a new numbered migration under `src/main/resources/migrations/`, append its filename to `migration-list.txt`. Never edit an applied migration. Do not edit applied migrations to a shared database.

6. **Tests:** add unit tests for your layer using temp SQLite / ephemeral ports; never touch the developer's `marquee.db`.

7. **Docs:** new or changed endpoints update `docs/api.md` and the test collection in the same PR.

8. **Verify:** `mvn -B clean verify` passes locally.

9. **Definition of done:**
   - Works, demonstrated with curl or the test collection
   - Error cases return correct status code and single envelope
   - Unit tests added (`mvn verify` passes)
   - Docs updated (`docs/api.md`, test collection if endpoints changed)
   - Reviewed and approved by a teammate; green CI

10. **Push, open PR into `main`, get ≥1 approving review + green CI, squash-merge.**

## What NOT to do
- Do not modify application source, tests, build files (`pom.xml`), existing project documentation, or CI outside your assigned task.
- Do not add dependencies or change architecture.
- No commits, pushes, merges, deployments, or destructive operations (this skill guides the agent; execution follows `AGENTS.md` boundaries).
- Do not claim planned features (e.g. Thymeleaf browser UI, screening-room API exposure) are implemented.
