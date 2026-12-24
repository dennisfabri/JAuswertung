# Time input tests wait for a fixed number of EDT turns

## Problem

`PTimeInputPluginTest` (`type`, `append`) waits for two empty `invokeAndWait` calls after changing a field, and
`ZeiteingabeComparisonTest.flush` waits for four (`jauswertung-plugins-input`). The numbers follow the depth of the
`invokeLater` chain in `SessionedDocumentListener` and `TimeInputListener`. If a later step adds one more hop,
the assertions run before the input is processed and fail with a wrong value or a missing event, which does not
point to the cause.

Found in the review of the changes since `6f65bfa0`.

## Proposal

Use one shared helper that waits until the EDT has run all events queued so far (repeat empty `invokeAndWait`
calls until the event queue is empty, with an upper limit), and explain in its comment why it is needed.

## Acceptance criteria

- Both test classes use the same helper and no fixed number of turns.
- Adding one more `invokeLater` to the input chain does not break them.
