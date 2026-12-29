# Task Report

## Summary
What was done, in one or two sentences.

## Changes
| File | Change |
|---|---|
| (path) | (what and why) |

## Verification
- `mvn -B verify` — pass/fail
- Relevant test class(es) run
- JaCoCo coverage reviewed for new/changed paths

## Layering & ownership check
- [ ] Handler → service → repository respected
- [ ] No SQL or HTTP types in wrong layer
- [ ] Review requested from affected layer owners (if any)
- [ ] `docs/api.md` and test collection updated (if endpoints changed)

## Notes / blockers
Unresolved questions or follow-ups.

## Linked records
- PR: (link)
- Issue/task: (link)
