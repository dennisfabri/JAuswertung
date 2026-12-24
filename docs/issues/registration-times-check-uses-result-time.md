# The check list of registration times checks the result time against the record

## Problem

The tab "Meldezeiten" of "Eingabe prüfen" (`ZeitenPrueflistePanel` with `MeldezeitenStrategy`,
`jauswertung-plugins-checks`) uses the same record check as the tab "Zeiten": when a field loses the focus it checks
`s.getZeit(disziplin)`, the result time, not the registration time just entered. So a registration time faster than the
record is accepted without a question, and a result time faster than the record is asked about again while only the
registration time was changed.

Found while moving the tab "Zeiten" to the service `ZeiteingabeService` (step 2.5 of `docs/migration.md`); the behaviour
was kept for both tabs.

## Proposal

Decide whether registration times need a record check at all. If yes, check the entered registration time
(`ZeitartStrategy.getZeit`); if not, ask only in the tab "Zeiten".

## Acceptance criteria

- Entering a registration time never asks about the result time (end-to-end test in `PrueflisteE2ETest`).
- The tab "Zeiten" asks as before.
