# Column selection of the registration list applies to the wrong columns

`RegistrationPrinter.checkDialog()` builds the column-selection dialog without an entry for the column
"Meldeplatz" (`ReportedRank`), which `DataTableUtils.registration(..., RegistrationDetails.SHORT, ...)` prints
between "Geschlecht" and "Meldepunkte". `DataTableUtils.remove` maps the selection to the columns by index, so:

- every checkbox from "Meldepunkte" on hides or shows the column before it, and
- the last column ("Qualifikation") is always printed, because it has no checkbox.

The Startunterlagenkontrolle and the Dopingkontrolle (`ASelectionlistPrinter`) had the same defect; it was fixed there by
adding the missing entry, covered by `ASelectionlistPrinterTest`. The same fix and test apply here.
