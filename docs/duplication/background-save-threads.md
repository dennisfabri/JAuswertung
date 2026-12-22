# Autosave and timed backup are written twice

`MImportExportPlugin.AutomaticSave` (`jauswertung-plugins-importexport`) and `OBackupPlugin.TimedBackup`
(`jauswertung-plugins-file`) are the same loop: a daemon thread at minimum priority that saves through
`Kopiensicherung` and then sleeps in short steps until the interval ends. Copying, writing and stopping are shared
there already; the thread and its waiting loop are not.

Found by the architecture review of 2026-12-18.

## Done when

One periodic "save a snapshot copy" helper serves both plugins, which differ only in interval, file name and switch.
