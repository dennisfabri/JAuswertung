# Open Issues

Open findings from code work that are not fixed yet. Each issue is a self-contained file; once it is fixed and
verified, delete the file and its row here (see `AGENTS.md` → *docs/issues/*). Keep this README with its table even
when no issues are open.

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = wrong results or lost/corrupted data; Medium = a feature fails or misleads, with a workaround;
  Low = no user-visible effect, or only inconvenience.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Issue | Severity | Size | Summary |
| --- | --- | --- | --- |
| [Informationsbereich der Laufliste abgeschnitten](laufliste-information-abgeschnitten.md) | Low | S | Letzte Zeile der Informationen im Fenster "Laufliste" halb verdeckt |
| [Tippfehler "Qualifiktionen berücksichtigen"](tippfehler-qualifikationen-beruecksichtigen.md) | Low | S | Option im Laufliste-Assistenten falsch geschrieben |
| [Strafdialoge mit gleichem Titel](strafdialoge-gleicher-titel.md) | Low | S | Strafe per Code und Strafpunkte vergeben heißen beide "Strafpunkteeingabe" |
