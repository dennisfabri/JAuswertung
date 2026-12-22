# The application variants share their core by mode switch or by copy

## Finding

JTeams reuses `SessionPlugin` (formerly `CorePlugin`) through `Filemode {Competition, Teammembers}`; the Veranstaltungswertung has a parallel
`VeranstaltungCorePlugin` sharing only `FileCore` (4 methods); the `jauswertung` module is both the JAuswertung
application and the dispatcher for all file types, so it depends on `jteams` and `jauswertung-veranstaltungswertung`.
The core accumulates per-variant branches, and no application can ship alone.

Found by the overall architecture review of 2026-12-19; listed in [README.md](README.md) (A12).

## Suggested approach

After the session of [../migration.md](../migration.md) exists: a generic document session (file, dirty flag, load/save, change
publication) serves all three; a separate launcher/distribution module holds the dispatcher.

## Done when

Each application has its own core on the shared document session, and the dispatcher lives in its own module.
