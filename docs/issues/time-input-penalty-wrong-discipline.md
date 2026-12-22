# Penalties typed into the time input go to the wrong discipline and can empty the field

## Problem

In "Zeiteingabe" (`PTimeInputPlugin`, `jauswertung-plugins-input`), the letters typed into a time field give penalties:
`d` (disqualification), `w` (withdrawn), `n` (did not start), `f`/`b` (did not finish) and `#` (no penalty). They
reach `DirectTimeInputAdapter.addStrafe` and `setStrafen`, which pass the row index instead of the selected discipline:
`swimmers[index].addStrafe(index, penalty)` and `swimmers[index].setStrafen(index, penalties)`.

- When the row number equals the number of the selected discipline (first row and first discipline, second row and
  second discipline, …), the result is correct by chance.
- Otherwise the penalty goes to the discipline numbered like the row, and the selected discipline keeps its points.
- If the row index is at least the number of disciplines, `ASchwimmer.addStrafe` reads `strafen[index]` outside the
  array, and the input fails.

`#` also checks `getStrafen(disciplineNumber)` but clears the list of discipline `index`. The penalty button and the
`#` key on it (`PenaltyKeyListener`) use `disciplineNumber` correctly. Only competitions without heats are affected;
for heat-based ones the panel is disabled.

Confirmed on 2026-12-22 with a throwaway test that drives the real input fields of the plugin (two disciplines, "d"
typed):

- Second row, first discipline selected: the disqualification goes to the second discipline.
- First row, second discipline selected: it goes to the first discipline.
- Fourth row: `ArrayIndexOutOfBoundsException: Index 3 out of bounds for length 2` on the EDT, and the "d" stays in the
  field.

### A stored time disappears from the field

A second defect in the same panel makes it worse. When a row shows a time that was already stored (loaded with the
competition, or entered before the row was filled again), typing a command letter at its end empties the field. "#"
behind "1:00,00" leaves an empty field, and with a penalty in a matching row the penalty is removed too.

`setTime` and `setInput` write the field with its `SessionedDocumentListener` removed, so the listener still remembers
"" as the field's last value. `TimeInputListener` answers a command letter with that remembered value, and `cleanup`
writes it back into the field. `PHeatInputPlugin` calls `SessionedDocumentListener.updateWith` after writing its
fields; `PTimeInputPlugin` does not, and declares `dl` only as `DocumentListener[]`. Since the remembered value is
also empty, "n" and "f" are accepted even though the field showed a time.

The stored time itself stays in the model: no event is sent, and results still show it. But the user sees an empty
field and is likely to type the time again or leave it, and the next input in that field replaces the stored time.

Reproduced on 2026-12-22 with a throwaway test: the time 1:00,00 stored first, then the row filled with the start number,
then "#" appended to the field.

- Without a penalty: the field is empty and nothing is sent; the time is still 6000 in the model.
- With "WD" in the first row and first discipline: the field is empty, the penalty is removed, and "SetPenalty" is sent.
- With "WD" in the second row and first discipline: the field is empty, the penalty stays (first defect), and
  "SetPenalty" is sent for the first discipline anyway.

A time typed in the same session is not affected; then the listener knows the value, and "#" leaves the field alone.

## Proposal

- Pass `disciplineNumber` in both methods of `DirectTimeInputAdapter`.
- Declare `dl` as `SessionedDocumentListener[]` and call `updateWith` with the new text in `setTime` and `setInput`,
  as `PHeatInputPlugin` does.

## Acceptance criteria

- `d` typed in the second row with the second discipline selected disqualifies that swimmer in the second discipline
  (test in `PTimeInputPluginTest`).
- `#` removes the penalties of the selected discipline only.
- "#" appended to a time that was stored before the row was filled leaves the time in the field (test).
