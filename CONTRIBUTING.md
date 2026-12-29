# Contributing to Marquee

## Working solo

This is solo work: there are no layer owners and no required reviews. Each layer
still only calls the one below it (handler -> service -> repository), and method
signatures between layers should be agreed on early and written down in the PR
or issue before implementing.

## Code style

Checkstyle config: `config/checkstyle/checkstyle.xml`, based on google_checks.
CI reports checkstyle warnings in the log without failing the build.

## Workflow

1. Pick an issue (or task from the board) and assign yourself.
2. Branch from an up-to-date `main`:
   `git checkout -b feat/films-repository`
3. Commit small and often. Each commit does one thing.
4. Push and open a pull request into `main` using the PR template.
5. Get a **green CI**. No approving review is required (solo work).
6. Squash-merge. The branch is deleted automatically.

Nobody pushes directly to `main`, including the project lead. This is enforced
by branch protection.

## Branch names

`feat/<topic>`, `fix/<topic>`, `docs/<topic>`, `test/<topic>`, `chore/<topic>`

## Commit messages

Format: `<type>: <imperative summary>` (72 characters or fewer)

```
feat: add FilmRepository.findById
feat: validate film payload in FilmService
fix: enable foreign keys on every connection
docs: document pagination defaults
test: cover 405 on /genres
```

Types: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`.

## Pull requests

- Keep PRs small and focused (aim for under ~400 changed lines).
- Describe what changed, why, and how you tested it.
- Check layering, error envelope, status codes, tests, docs.
- Resolve all conversations before merging.

## Code rules

- Respect the layers: handler -> service -> repository.
    - **Handlers** parse HTTP and write HTTP. No business rules, no SQL.
    - **Services** validate and decide. No HTTP types, no SQL.
    - **Repositories** run SQL. No business decisions, no HTTP types.
- All errors use the single envelope: `{"error": {"code", "message", "details"}}`.
- Hand-written SQL with **parameterised queries** only. Never concatenate user input.
- Every connection runs `PRAGMA foreign_keys = ON`.
- The server must never crash on bad input; every failure maps to a status code.
- New or changed endpoints update `docs/api.md` and the test collection in the same PR.

## Definition of done

- [ ] Works, and demonstrated with curl or the test collection
- [ ] Error cases return correct status code and envelope
- [ ] Unit tests added for your layer (`mvn verify` passes)
- [ ] Docs updated (`docs/api.md`, design decisions if you made a choice)

## Local setup

```bash
mvn -B verify
java -jar target/marquee.jar
```