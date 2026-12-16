# ADR 0002: Run CI with GitHub Actions


## Context

The team needs the full test suite to run automatically on pushes and pull requests. A failed verification should prevent the change from being approved and merged.

## Decision

Use GitHub Actions with Temurin Java 21 and Maven's `clean verify` lifecycle. Run on every branch push, pull requests targeting `main`, and manual dispatch. Upload Surefire reports for diagnosis and the runnable JAR after successful verification.

## Alternatives considered

- Run tests manually: low setup, but depends on each contributor remembering to run them.
- Use a separate CI provider: possible, but GitHub Actions is already integrated with the repository and PR workflow.

## Consequences

The workflow provides repeatable build and test evidence and stores a short-lived build artifact. Repository administrators must configure branch protection to require the `Java 21 build and tests` status check; workflow YAML alone cannot enforce merge rules. The project has no deployment environment or approved deployment credentials, so this ADR defines CI, not automatic production deployment. Deploy only after the team chooses and secures a target.
