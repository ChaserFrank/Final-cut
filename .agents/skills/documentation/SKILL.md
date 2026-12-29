---
name: documentation
description: Update Final Cut docs (`docs/api.md`, test collection, ADRs, reference docs) without changing historical meaning.
---

# Skill: Documentation

## Purpose
Keep Final Cut's documentation accurate, consistent, and grounded in the actual repository.

## Grounding rule
Ground every claim in `source`, `pom.xml`, `README.md`, `CONTRIBUTING.md`, `docs/`, ADRs, and CI configuration. Do not invent project facts or claim planned features are implemented.

## Where docs live

| Doc | Purpose |
|---|---|
| `docs/api.md` | Full API reference with every status code per endpoint |
| `docs/openapi.yaml` | OpenAPI 3.0 specification |
| `docs/design-decisions.md` | Decision rationale (why, not just what) |
| `docs/er-diagram.md` | Entity-relationship diagram |
| `docs/adr/` | Architecture decision records (historical — do not rewrite) |
| `docs/retrospective.md` | Team retrospective |
| `README.md` | Getting started, config, API overview, logging, testing, architecture |
| `CONTRIBUTING.md` | Ownership, workflow, code rules |

## Rules

### Endpoint changes
New or changed endpoints update `docs/api.md` and the test collection in the same PR (per `CONTRIBUTING.md` definition of done).

### ADRs are historical
Do not rewrite existing ADRs or change their historical meaning. Summarize them in `.agents/reference/engineering-decisions.md` without altering the originals.

### Logging (current behaviour — do not contradict)
- Normal events → log file (`marquee.log`) + SQLite `log_events` table
- Normal event console logging removed (commit `df07975`, inefficient)
- Failure events (`logging.failure`) → `stderr`; logging never breaks a request
- ADR 0003's older implementation-status note is preserved as historical documentation

### Planned vs existing
Do not claim planned features are implemented (e.g. Thymeleaf browser UI, screening-room API exposure). Mark them clearly as planned.

## Definition of done
- [ ] Docs match actual source behaviour
- [ ] `docs/api.md` and test collection updated for any endpoint change
- [ ] No contradictions with `README.md`, ADRs, or CI config
- [ ] ADRs left unchanged (historical meaning preserved)
