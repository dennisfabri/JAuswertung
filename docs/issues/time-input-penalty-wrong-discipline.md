# Penalties typed into the time input go to the discipline numbered like the row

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

## Proposal

Pass `disciplineNumber` in both methods of `DirectTimeInputAdapter`.

## Acceptance criteria

- `d` typed in the second row with the second discipline selected disqualifies that swimmer in the second discipline
  (test in `PTimeInputPluginTest`).
- `#` removes the penalties of the selected discipline only.
