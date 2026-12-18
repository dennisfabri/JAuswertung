# Saving overwrites the file in place

## Problem

`OutputManager.speichereObject(String, Object, Hashtable)` (`jauswertung-io`, `OutputManager.java:62-73`) opens
`new FileOutputStream(name)` on the target file and only then serializes into it. Opening truncates the existing file,
so a failure during the write (disk full, USB stick removed, crash, an XStream exception, a
`ConcurrentModificationException`, see [model-read-off-edt.md](model-read-off-edt.md)) leaves a truncated or empty file:
the last good state on disk is gone. The exception is caught, printed and turned into `false`.

- Manual save shows "SaveFailed", but the old file is already destroyed.
- Autosave (`MImportExportPlugin.autosave`) and timed backup (`OBackupPlugin.doBackup`) ignore the result of
  `CorePlugin.saveCopyAs`, so a broken `-autosave.wk` or backup goes unnoticed.
- All formats written through this method are affected: `.wk`, `.wkmm`, `.rwe`, `.def`, `.vs`.

Found by the architecture review of 2026-12-18.

## Proposal

Write into a temp file in the same directory, close it, then `Files.move(temp, target, ATOMIC_MOVE, REPLACE_EXISTING)`
(fall back to a non-atomic replace where the file system cannot move atomically). Use try-with-resources and delete the
temp file on failure. Optionally report the cause instead of a bare `false`.

## Acceptance criteria

- A save that fails while writing leaves the previous file unchanged (test with an object whose serialization throws).
- A successful save replaces the file as before; `CompatibilityTest` stays green.
- Autosave and backup log a failed save instead of ignoring it.
