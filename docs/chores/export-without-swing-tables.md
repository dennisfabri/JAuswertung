# Exports use Swing table models as their data model

## Finding

CSV, Excel, PDF and EasyWK exports are built from `ExtendedTableModel`/`JTable` created by `DataTableUtils`
(`jauswertung-swing`, 1,911 lines); 12 of 53 source files of `jauswertung-io` import Swing, AWT, print or jutils GUI
types. Headless use (`MassExport`, the HTTP server) pulls in AWT, report content cannot be tested without Swing types,
and the two largest classes (`ImportUtils` 2,442 lines, `DataTableUtils`) are static collections every export change
passes through. The module order is documented, so this is a cost, not a rule violation.

Found by the architecture review of 2026-12-18.

## Suggested approach

A plain table value type (rows, title rows, alignment) in `jauswertung-data`, produced by `DataTableUtils`, with an
adapter to `TableModel` for UI and print. Split `ImportUtils` along `ImportExportTypes`. One report at a time;
`CompatibilityTest` snapshots are the safety net.

## Done when

`jauswertung-io` exports without Swing types.
