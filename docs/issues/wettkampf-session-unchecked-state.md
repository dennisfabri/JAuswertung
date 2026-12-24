# WettkampfSession accepts any competition for a mode, loads without marking a change and is not thread-safe

## Problem

Three weak spots of `WettkampfSession` (`jauswertung-core`), carried over unchanged from `CorePlugin`:

- `setMode(mode, empty)` (line 52) accepts any competition. The mode `Teammembers` needs a `MannschaftWettkampf`;
  with another type, saving fails later with a `ClassCastException`. The only caller passes the right type.
- `load` replaces the competition without marking a change (line 121), while `setWettkampf` does (line 75).
- `wk` and `name` (lines 33-34) are written from different threads without synchronization; only the lock
  handling is `synchronized`.

Found in the review of the changes since `6f65bfa0`.

## Proposal

Check the type in `setMode` (or create the empty competition per mode in the session), wrap the assignment in
`load` in `startModelChange()`, and decide how the session is shared between threads before the first service
uses it outside the EDT (`volatile` fields at least, documented in the class).

## Acceptance criteria

- `setMode(Teammembers, <EinzelWettkampf>)` is rejected at once (test).
- Loading marks a change like `setWettkampf` (test in `WettkampfSession*Test`).
- The thread rules of the session are documented in the class.
