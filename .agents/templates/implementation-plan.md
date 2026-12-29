# Implementation Plan

## Goal
One-sentence statement of what this change achieves and why.

## Scope
- In scope: (files, layers, endpoints)
- Out of scope: (explicitly excluded work)

## Ownership (from CONTRIBUTING.md)
| Layer | Package | Owner |
|---|---|---|
| Handlers | `com.marquee.handler` | Fidel Shikokoti |
| Services | `com.marquee.service` | Jackson Macharia |
| Repositories | `com.marquee.repository` | Francis Kimani (lead) |

## Layer contract
Agree method signatures between layers before implementing; write them in the PR/issue.

## Migration (if schema changes)
- New numbered file under `src/main/resources/migrations/`
- Append filename to `migration-list.txt`
- Never edit an applied migration
- Add repository/migration tests using temp SQLite

## Definition of done
- [ ] Works, demonstrated with curl or the test collection
- [ ] Error cases return correct status code and single envelope
- [ ] Unit tests added for your layer (`mvn -B verify` passes)
- [ ] Docs updated (`docs/api.md`, test collection if endpoints changed)
- [ ] Reviewed and approved by a teammate; green CI

## Linked records
- PR: (link)
- Issue/task: (link)
