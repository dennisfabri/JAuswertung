# Autosave and timed backup are written twice

`MImportExportPlugin.AutomaticSave` (`jauswertung-plugins-core`, `MImportExportPlugin.java:143`) and
`OBackupPlugin.TimedBackup` (`OBackupPlugin.java:221`) are the same loop: a daemon thread at minimum priority that takes
`synchronized (core.getWettkampf())`, calls `core.saveCopyAs` with a derived file name, ignores the result and sleeps in
100 ms steps until the interval ends. Both carry the same defects
([model-read-off-edt.md](../issues/model-read-off-edt.md), [save-not-atomic.md](../issues/save-not-atomic.md)), so a fix
has to be made twice.

Found by the architecture review of 2026-12-18.

## Done when

One periodic "save a snapshot copy" helper serves both plugins, which differ only in interval, file name and switch.
