---
name: code-review
description: Review a Final Cut pull request for layering, error envelope, status codes, tests, and docs, respecting ownership boundaries.
---

# Skill: Code Review

## Purpose
Review a Final Cut (Marquee) pull request consistently, checking architecture boundaries, conventions, and the definition of done.

## Grounding rule
Ground every claim in `CONTRIBUTING.md`, `README.md`, `docs/`, `pom.xml`, CI config, and source. Do not invent project facts.

## Ownership (`CONTRIBUTING.md`) — request review from affected layer owners

| Layer | Package | Owner |
|---|---|---|
| Handlers | `com.marquee.handler` | Fidel Shikokoti |
| Services | `com.marquee.service` | Jackson Macharia |
| Repositories | `com.marquee.repository` | Francis Kimani (lead) |

## Review checklist

### Layering (handler → service → repository)
- [ ] Handlers parse/write HTTP only — no business rules, no SQL
- [ ] Services validate and decide — no HTTP types, no SQL
- [ ] Repositories run parameterized SQL only — no business decisions, no HTTP types
- [ ] Each layer only calls the one below it

### Correctness & conventions
- [ ] All errors use the single envelope: `{"error": {"code", "message", "details"}}`
- [ ] Hand-written parameterized queries; no string concatenation of user input
- [ ] Every connection runs `PRAGMA foreign_keys = ON`
- [ ] Status codes match contract: 400 (validation/bad query), 404 (not found), 405 (wrong method), 409 (duplicate), 500 (unexpected)
- [ ] Multi-table writes use `TransactionManager` (all or none)
- [ ] Schema changes: new numbered migration + append to `migration-list.txt`; never edit an applied migration

### Tests & docs
- [ ] Unit tests added for the changed layer
- [ ] `mvn -B verify` passes locally
- [ ] JaCoCo coverage reviewed for new/changed paths (`target/site/jacoco/index.html`)
- [ ] `docs/api.md` and test collection updated (if endpoints changed)
- [ ] Server never crashes on bad input; every failure maps to a status code

### PR quality (`CONTRIBUTING.md`)
- [ ] Small, focused (aim < ~400 changed lines)
- [ ] Describes what changed, why, and how tested
- [ ] Commit messages: `<type>: <imperative summary>` (≤72 chars)

## Decision
- Approve, or request changes with specific comments.
- Resolve all conversations before merging.

## Template
Use `.agents/templates/code-review-report.md` to record the review.
