# Penalties typed into the time input go to the discipline numbered like the row

## Problem

In "Zeiteingabe" (`PTimeInputPlugin`, `jauswertung-plugins-input`), the letters typed into a time field give penalties:
`d` (disqualification), `w` (withdrawn), `n` (did not start), `f`/`b` (did not finish) and `#` (no penalty). They
reach `DirectTimeInputAdapter.addStrafe` and `setStrafen`, which pass the row index instead of the selected discipline:
`swimmers[index].addStrafe(index, penalty)` and `swimmers[index].setStrafen(index, penalties)`.

- In the first row with the first discipline selected, the result is correct by chance.
- In any other row, the penalty goes to the discipline numbered like the row, and the selected discipline keeps its points.
- If the row index is at least the number of disciplines, `ASchwimmer.addStrafe` reads `strafen[index]` outside the
  array, and the input fails.

`#` also checks `getStrafen(disciplineNumber)` but clears the list of discipline `index`. The penalty button and the
`#` key on it (`PenaltyKeyListener`) use `disciplineNumber` correctly. Found by reading the code during step 2.1 of
`docs/migration.md`; not reproduced in the UI.

## Proposal

Pass `disciplineNumber` in both methods of `DirectTimeInputAdapter`.

## Acceptance criteria

- `d` typed in the second row with the second discipline selected disqualifies that swimmer in the second discipline
  (test in `PTimeInputPluginTest`).
- `#` removes the penalties of the selected discipline only.
