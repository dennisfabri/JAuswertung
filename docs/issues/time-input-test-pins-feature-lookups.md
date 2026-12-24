# A time input test pins unrelated feature lookups

## Problem

`PTimeInputPluginTest.eineUngueltigeZeitWirdNichtGespeichertUndNichtGemeldet` (`jauswertung-plugins-input`,
line 157) ends with `verifyNoMoreInteractions(controller)` after verifying the two `getFeature` lookups for
`de.df.jauswertung.core` and `de.df.jauswertung.editor`. The test is meant to show that an invalid time is neither
stored nor reported, but it also fails when the plugin looks up one feature more or less, which has nothing to do
with that.

Found in the review of the changes since `6f65bfa0`.

## Proposal

Replace the two `getFeature` verifications and `verifyNoMoreInteractions` by
`verify(controller, never()).sendDataUpdateEvent(...)` for the event methods the plugin can call.

## Acceptance criteria

- The test checks only that the time is not stored and no update event is sent.
- It still fails when an invalid time is reported (check by changing the code temporarily).
