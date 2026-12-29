# Code Review Report

## PR / change
(link + summary)

## Reviewer
(name)

## Layering
- [ ] Handler → service → repository respected
- [ ] Handlers: parse/write HTTP only, no business rules or SQL
- [ ] Services: validate/decide only, no HTTP types or SQL
- [ ] Repositories: run parameterized SQL only, no business decisions or HTTP types

## Correctness
- [ ] Error envelope: `{"error": {"code", "message", "details"}}`
- [ ] Parameterized queries only; no string concatenation of user input
- [ ] `PRAGMA foreign_keys = ON` on connections
- [ ] Status codes match README/contract (400/404/405/409/500)
- [ ] Cascades and transactions correct for multi-table writes

## Tests & docs
- [ ] Unit tests added for the changed layer
- [ ] `mvn -B verify` passes
- [ ] `docs/api.md` and test collection updated (if endpoints changed)
- [ ] JaCoCo coverage reviewed for new/changed paths

## Decision
- [ ] Approve
- [ ] Request changes (list below)

## Comments
(required for request-changes; optional otherwise)
