# Two-dimensional selection arrays can mix up their dimensions

Selections of age groups and sexes are passed around as plain `boolean[][]`. The usual layout is
`selected[Geschlecht][Altersklasse]` (index 0 = female, 1 = male), as `JSelectionDialog.reallyPrint` creates it and
`PrintUtils.getFullResultsPrintable` reads it. Nothing in the type says which dimension is which, and the model itself
uses other layouts, e.g. `AWettkampf.inputStatusPerDiscipline()` is `[Altersklasse][Disziplin][Geschlecht]` and
`inputStatusZusatzwertung()` is `[Altersklasse][Geschlecht]`. Code that loops over these arrays easily swaps the
dimensions or bounds a loop by the wrong length.

`ResultsPrinter` had exactly this bug: its completeness check ran the age-group loop only up to 2, so incomplete age
groups from the third on were printed as final results (fixed in "Vollständigkeitsprüfung beim Ergebnisdruck
korrigiert").

## Already checked

Consistent with `[Geschlecht][Altersklasse]`: `JSelectionDialog`, `ResultsPrinter`, `PrintUtils`, `PPrintPlugin`,
`APerDisciplinePrinter`, `GraphUtils` (certificates), `PenaltyUIUtils`, `DataTableUtils` (Zusatzwertung results).

`PResulttablePlugin` builds its print selection with the right layout, but some paths pass arrays that only cover the
first age group (see the print audit findings).

## To check

Every other `boolean[][]` (and comparable `[..][..]` arrays indexed by age group, sex or discipline), at least in:

- `jauswertung-data`: `AWettkampf` (input status arrays and their callers)
- `jauswertung-io`: `ExcelWriter`
- `jauswertung-plugins-editor`: `ResultSelectionUtils`, `PenaltyPluginUtils`
- `jauswertung-plugins-print`: `DocumentsPrinter`, `DocumentsEinzelwertungPrinter`, `PenaltylistePrinter`,
  `ResultsPerDisciplinePrinter`, `ResultsWithDetailedFilterPrinter`, `ZWResultsPrinter`
- `jauswertung-print`: `PrintableCreator`, the remaining methods of `PrintUtils`

For each: which layout the producer creates, whether every consumer indexes it the same way, and whether every loop is
bounded by the length of the dimension it walks. Fix wrong ones with a test, as for `ResultsPrinter`.

Then decide whether to replace the raw arrays by a small type (e.g. a record with `isSelected(int altersklasse, boolean
maennlich)`), so the layout can no longer be confused.
