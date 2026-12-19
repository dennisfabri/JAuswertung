# The read model is built as Swing table models

## Finding

"Which rows and columns make up a result list, heat list or statistics" is a domain query, but it exists only as code
that produces `JTable` models: `DataTableUtils` (1,911 lines) and `TableHeatUtils` (1,094) in `jauswertung-swing`,
`StatisticsUtils` (742) in print. Print, CSV, Excel, HTML, PDF, EasyWK and the HTTP server all consume them; 12 of 53
source files of `jauswertung-io` import Swing, AWT, print or jutils GUI types, and the HTTP `DataProvider` imports
`PrintUtils`. Headless use (`MassExport`, HTTP server, ISC upload) pulls in AWT, report content cannot be tested
without Swing types, and output depends on print-option statics ([static-output-options.md](static-output-options.md)).
A new export format or a JSON feed for a live-results site has to go through table models.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A3; extends the finding of 2026-12-18 that exports use Swing table models).

## Suggested approach

A `jauswertung-reports` module directly above data with UI-free report models (records such as `Ergebnisliste`,
`Laufuebersicht`, `Statistik` with typed rows, title rows, alignment) and their providers; table models, printables
and exporters become renderers. Report by report, starting with results (best test corpus); `CompatibilityTest`
snapshots are the safety net. Split `ImportUtils` along `ImportExportTypes` separately
([import-export-matrix.md](import-export-matrix.md)).

## Done when

Results, heats and statistics come from report models, and `jauswertung-io` exports without Swing types.
