# Print and export options are static mutable fields

## Finding

`PrintUtils` has 11 public static flags (`jauswertung-print`, `PrintUtils.java:68-92`); `JResultTable`,
`ZWTableCellRenderer`, `SchwimmerDisziplin`, `CsvExporter.excelmode` and `TimeWarnings` have more. Option plugins
(e.g. `OPrintOptionsPlugin`) copy them from the machine's `Preferences` at start and on change
(`Utils.getPreferences()`: 86 calls in 26 files).

- The same `.wk` prints and exports differently per machine.
- HTTP worker threads read the flags unsynchronized.
- Tests have to change globals (`PenaltiesPrintableTest`, `PseudoTableTest`) and depend on their order.

Found by the architecture review of 2026-12-18.

## Suggested approach

An immutable `PrintOptions`/`ExportOptions` record built from the preferences by the options plugin and passed to the
printable creators and exporters (`APrinter.captureSelection` is the natural entry point). Flag by flag.

## Done when

No public static option field remains in print and export code.
