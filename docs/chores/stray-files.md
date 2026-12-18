# Stray files in the repository

## Finding

- `fix`: a CRLF-fixing shell script tracked at the repository root.
- `jauswertung-setup/src/install4j.install4j~`: editor backup next to the installer project.
- `BugReportViewer` (lines 52, 57) writes to `"../../../../bug.wk"`.

Found by the architecture review of 2026-12-18.

## Done when

The two files are gone or moved to a documented place, and `BugReportViewer` writes to a path given as parameter or a
temp file.
