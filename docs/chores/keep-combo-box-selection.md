# Keeping a combo box selection while its items are replaced has no shared method

Many panels refill a combo box after a data update (age groups, organisations, heats, disciplines) and then try to
restore what the user had selected. Each does it by hand, in one of three ways. `6b5fb021` fixed one of them
(`RegisteredTeamnamesPrinter`): its selection was restored by position and jumped to another organisation when one was
added or removed before it. It now restores by value, falling back to "Alle".

## Restored by position, although the items are names

When an item is added or removed before the selected one, the selection jumps to a neighbour, or to the first or last
entry. With a printer, the user may print a different age group than they had chosen.

- `APerDisciplinePrinter`, `ListOfMedalsPerDisciplinePrinter` (`jauswertung-plugins-print`): age groups and scoring
  groups (`agegroup`).
- `BrokenRecordsPrinter`, `BrokenLimitsPrinter`: age groups plus "Alle".
- `PRegistrationInternalEinzelPlugin`, `PRegistrationInternalMannschaftStaffelPlugin` (`jauswertung-plugins-input`):
  `altersklasse`.
- `PSearchPlugin.updateAks`: age groups plus "Alle"; keeps "Alle" by checking for the last index.
- `PResulttablePlugin.updateAks`: `altersklasse`.
- `PHeatInputPlugin` (two places): heats by name.
- `JTimePanel.updateHeats` (`elektronischezeit`): heats from the timing data.

## Restored by value, each in its own way

- `RegisteredTeamnamesPrinter` (since `6b5fb021`): `getIndexOf`, fallback "Alle".
- `PRegistrationInternalEinzelPlugin`, `PRegistrationInternalMannschaftStaffelPlugin`: `gliederung`, by a loop
  over the items, fallback the first one.
- `SelectOrganisationPlugin` (`jteams`): `contains` on the source list.
- `AKEditorPanel.updateStartGroups`/`updateResultGroups` (`jauswertung-akeditor`): `setSelectedItem` in a
  `try`/`catch`. The `catch` never runs: a non-editable `JComboBox` ignores an item it doesn't contain, so the
  fallback to the first entry only works because a new model starts there.

## Restored by position on purpose

Here the index is the meaning (discipline number, lane, sex, round), so position is correct. They still repeat the same
clamping and the "last entry stays last" rule ("Alle", "Endergebnis", "Mehrkampf"):
`ResultsPrinter` (`discipline`), `PenaltylistePrinter` (`disziplin`), `AFilledKartenPrinter.updateBahnen`,
`PTimeInputPlugin` (`discipline`), `PResulttablePlugin` (`disziplin`, `runde`, `geschlecht`),
`PSearchPlugin` (`geschlecht`).

`FilterPlugin` is out of scope: its selection comes from the competition (`getCurrentFilterIndex`), not from the
previous selection.

## Proposal

One method in `jauswertung-swing` (e.g. `de.df.jauswertung.gui.util.ComboBoxes`), used by all of the above:

- `replaceItems(JComboBox<T> box, List<T> items, T fallback)`: keeps the selected item if `items` still contains it
  (by `equals`), otherwise selects `fallback`, otherwise the first item; selects nothing for an empty list.
- A variant for the "by position on purpose" group that keeps the index, clamps it, and keeps a selected last entry on
  the new last entry.
- It replaces the model in one step, so listeners see one selection change instead of the intermediate ones from
  `removeAllItems`/`addItem`. Several callers guard against these with `isUpdating` flags or by removing their
  listener; check each of them when switching.

Points to check per site:

- Selecting by value needs unique labels. Check whether the rulebook editor enforces unique age group names, and
  whether heat labels can repeat (e.g. in the open-water list); where they can, compare the underlying object, not its
  label.
- Some callers keep a parallel index array (`indices` in `APerDisciplinePrinter` and
  `ListOfMedalsPerDisciplinePrinter`); it must be rebuilt in the same order as the items.
- Each switch from position to value changes behaviour and gets a test like `RegisteredTeamnamesPrinterTest`
  (select an entry, remove one before it, check that the selection stays).
