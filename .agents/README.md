# Agent Instruction Index — Final Cut (Marquee)

This directory holds agent-specific guidance for working in this repository. It does not replace `AGENTS.md`, `CONTRIBUTING.md`, `README.md`, or `docs/`.

## Root

- [`AGENTS.md`](../AGENTS.md) — universal rules, boundaries, workflow, stack, logging

## Reference

- [`reference/architecture.md`](reference/architecture.md) — verified current architecture (handler → service → repository)
- [`reference/engineering-decisions.md`](reference/engineering-decisions.md) — index and summary of existing ADRs and design decisions (historical meaning preserved)
- [`reference/project-scope.md`](reference/project-scope.md) — existing functionality, planned work, non-goals, unresolved questions

## Templates

- [`templates/implementation-plan.md`](templates/implementation-plan.md)
- [`templates/task-report.md`](templates/task-report.md)
- [`templates/code-review-report.md`](templates/code-review-report.md)

## Skills (per-task guidance)

| Skill | Purpose |
|---|---|
| [`skills/repo-orientation/SKILL.md`](skills/repo-orientation/SKILL.md) | Orient to the repository: stack, structure, conventions, where to ground claims |
| [`skills/feature-implementation/SKILL.md`](skills/feature-implementation/SKILL.md) | Implement a feature end-to-end through handler → service → repository |
| [`skills/testing-and-quality/SKILL.md`](skills/testing-and-quality/SKILL.md) | Run tests, coverage, JaCoCo; add tests with code changes |
| [`skills/code-review/SKILL.md`](skills/code-review/SKILL.md) | Review layering, error envelope, status codes, tests, docs |
| [`skills/documentation/SKILL.md`](skills/documentation/SKILL.md) | Update `docs/api.md`, test collection, ADRs, and reference docs |

## Grounding rule

Every project-specific claim must be grounded in the actual repository: source, `pom.xml`, `README.md`, `CONTRIBUTING.md`, `docs/`, ADRs, and CI configuration. Do not invent project facts or claim planned features are implemented.

## Boundaries

- Do not modify application source, tests, or existing project documentation outside the approved web-UI scope. Build files (`pom.xml`) and CI may be changed for the web-UI project (Thymeleaf dependency, checkstyle, coverage report).
- No commits, pushes, merges, deployments, or destructive operations.
