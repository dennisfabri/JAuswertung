# Background threads read the live competition without coordination

## Problem

The model is changed on the EDT, but several threads read, copy or serialize the live `AWettkampf` at the same time:

- `MImportExportPlugin.AutomaticSave` (every 5 minutes) and `OBackupPlugin.TimedBackup` (every minute) call
  `core.saveCopyAs`, which serializes the live model (and deep-copies it when a logo is set). Their
  `synchronized (core.getWettkampf())` blocks protect nothing: no code on the EDT takes that monitor.
  `AutomaticSave` also reads `menu[2].isSelected()` off the EDT.
- `http/DataProvider.sendData` runs `Utils.copy(wk)` on an HTTP worker thread for every request.
- `CorePlugin.dataUpdated` calls `checkAks()`, which starts a `new Thread` per update event that walks the rulebook
  (`checkAKsInternal`) and throws `IllegalStateException` into a thread nobody watches.
- `JImportWizard.ImportRunner` reads the live model and Swing widgets (`file.getText()`, the format selection,
  `setNextButtonEnabled`) off the EDT.

The result is intermittent: a `ConcurrentModificationException` (swallowed, and with
[save-not-atomic.md](save-not-atomic.md) a destroyed backup file), or a snapshot taken in the middle of a change that is
written as a valid file.

Found by the architecture review of 2026-12-18.

## Proposal

One helper that takes the snapshot on the EDT (`EDTUtils`/`invokeAndWait` around `Utils.copy(wk)`) and hands the copy
to the background work. Use it for autosave, backup and HTTP (the HTTP server can cache one snapshot per update event).
Run `checkAKsInternal` on the EDT or turn it into a test of the rulebooks; read the import wizard's widgets on the EDT
before the runner starts. One consumer at a time.

## Acceptance criteria

- No thread other than the EDT reads the live model in autosave, backup, HTTP export and import.
- Autosave and backup still write the same files.
- `checkAks` no longer starts a thread per update event.
