# Column selections of the registration printouts are duplicated

`ASelectionlistPrinter` (Startunterlagen- and Dopingkontrolle), `RegistrationPrinter` (Meldeliste),
`WeitermeldungPrinter` and `RegisteredTimesPrinter` each have a `columnSelection(boolean einzel)` that lists the
entries of their column-selection dialog. The four lists are nearly identical; they differ only in which columns are
pre-selected and in the "Teammembers" entry that only `ASelectionlistPrinter` has (its table is
`SHORT_WITH_TEAMMEMBERS`).

The entries must match the columns of `DataTableUtils.registration(...)` for the printer's `DETAILS`, in order. Two of
the four lists had lost the "Meldeplatz" entry, which shifted every selection after it by one column. A change to the
registration table must still be repeated in all four lists.

Possible shape: one method next to `DataTableUtils.registration` that returns the entries for a given
`RegistrationDetails` and competition type, with the printers supplying only their defaults. The tests per printer
(`*PrinterTest.offersOneEntryPerPrintedColumn` and the deselection tests) then reduce to one test of that method plus
the defaults.

## Column-count tests depend on an empty fixture

`offersOneEntryPerPrintedColumn` in `WeitermeldungPrinterTest` and `RegisteredTimesPrinterTest` only holds because
`RegistrationColumns.table` builds a competition without entries. With entries, `WITHOUT_IMPORT_ID` adds discipline
columns, which are deliberately not part of the selection (columns beyond `columns.length` are always printed). An
entry added to the fixture would break both tests although the printers are correct.

Fix with or before the merge: give the fixture one swimmer or team registered for its discipline, and compare the
dialog entries with the printed columns minus the discipline columns (e.g. a helper
`RegistrationColumns.selectableCount(einzel, details)`). The `SHORT…` tables have no discipline columns, and the
deselection tests look columns up by heading, so those stay unchanged.
