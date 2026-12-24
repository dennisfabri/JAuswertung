# The mean time cannot be entered in the heat input of competitions with heats

## Problem

In the heat input ("Laufeingabe", `PHeatInputPlugin`, `jauswertung-plugins-input`), `m` or `+` typed into a time field
opens the mean time editor. In competitions with heats (`isHeatBased()`, e.g. finals), nothing happens:
`LaufeingabePresenter.RundenbasierteLauflisteStrategy.oeffneMittelzeit` is empty; the call to
`FEditorPlugin.runMeanTimeEditor` had been commented out since the commit "Zeiteneingabe vereinheitlichen" (2023-02-05).
There is no beep or message either, so the input looks broken. The time input ("Zeiteingabe") offers no alternative,
because it is disabled for these competitions.

Workaround: calculate the mean time by hand and type it.

The old call would not work as it was. In competitions with heats, times and penalties are stored per round in
an `Eingabe` addressed by the id of the `OWDisziplin` (`setZeit(d.getId(), …)`, `runPenaltyEditor(wk, s, d.getId())`),
while `FEditorPlugin.runMeanTimeEditor` and `JMeanTimeEditor` only take a discipline number and write
`setZeit(int, …)`. They would write the time into the discipline instead of the round.

Found by reading the code while comparing the time input with the heat input (step 2.1 of `docs/migration.md`);
reproduced in the application on 2026-12-22.

## Proposal

Give `FEditorPlugin`/`JMeanTimeEditor` a variant for an `OWDisziplin` id that reads and writes the `Eingabe` of that
round, as the penalty editor already does, and call it from `RundenbasierteLauflisteStrategy.oeffneMittelzeit` with the
callback, so the input moves on to the next lane as in competitions without heats.

## Acceptance criteria

- `m` in the heat input of a competition with heats opens the mean time editor for that swimmer and round (test).
- The mean time is stored in the round's `Eingabe`, and the time of the discipline stays unchanged (test).
- Competitions without heats behave as before (`ZeiteingabeComparisonTest` stays green).
