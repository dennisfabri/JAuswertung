# Times entered in the check list cannot be undone on their own

## Problem

`JMissingInputFrame` ("Eingabe prüfen", `jauswertung-plugins-checks`) sends one update event "ChangeTime" when it
closes, without a swimmer as data. `MUndoPlugin` (`jauswertung-plugins-undoredo`) merges a "ChangeTime" into the
previous undo step when its data equals the swimmer of the last time entry; after any other event that swimmer is
`null`, so the check list's event always matches:

- Right after opening a competition the times of the check list get no undo step at all; "Rückgängig" stays
  disabled and they cannot be undone.
- After another change (e.g. a penalty) they become part of that change's step; one undo takes back both.

Found while writing `PrueflisteE2ETest` (step 2.5 of `docs/migration.md`): undo after closing the check list did
nothing.

## Proposal

Merge "ChangeTime" steps only when the event names a swimmer (`due.getData() != null`); an event without one gets
its own step.

## Acceptance criteria

- Times entered in the check list right after opening can be undone with one undo (end-to-end test).
- Consecutive time entries for the same swimmer in the time input still form one undo step.
