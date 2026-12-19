# Architecture rules live in prose, copied between repositories

## Finding

Each repository states its rules in its own `AGENTS.md`; sections such as *Coding Standards* and *Git Workflow* are
copied and have drifted between JAuswertung and jutils-legacy, and no build enforces the dependency rules
([enforce-module-rules.md](enforce-module-rules.md)). Old and new practices coexist: `printStackTrace` in main code
138 (JAuswertung) and 47 (jutils) vs. 0 in AlphaTiming, which follows the stricter rules (no static mutable state,
logic outside Swing classes, explicit migrations).

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (S8).

## Suggested approach

Move the common sections once into the workspace `AGENTS.md`; keep project files for what differs. Converge new code
on the stricter practices; enforce layer rules with ArchUnit and Enforcer instead of prose.

## Done when

Common rules exist once, and the dependency rules are checked by the build.
