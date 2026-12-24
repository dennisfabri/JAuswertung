# OK in the time editor does nothing when the time is unchanged

## Problem

The time editor (`JTimeEditor`, `jauswertung-plugins-editor`) closes on OK only when the time differs from the
stored one (`doOk`). If the user presses OK or Enter without changing the time, or with an empty field for a
swimmer without a time, the dialog stays open without a beep or message; only Cancel or Escape closes it. The
mean-time editor (`JMeanTimeEditor`) closes in the same situation.

Found by reading the code while moving the editor to the service `ZeiteingabeService` (step 2.4 of `docs/migration.md`);
`JTimeEditorTest.eineUnveraenderteZeitWirdNichtGemeldet` pins that nothing is stored or sent, not whether the
dialog closes.

## Proposal

Close the dialog in `doOk` also when the time is unchanged, without storing or sending anything, as
`JMeanTimeEditor` does.

## Acceptance criteria

- OK with an unchanged time closes the editor and sends no event (test).
- A changed, plausible or confirmed time is stored and closes the editor as before; a rejected one keeps it open
  (`JTimeEditorTest` stays green).
