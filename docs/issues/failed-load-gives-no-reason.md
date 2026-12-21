# A failed load gives no reason

## Problem

- `InputManager` turns every failure into `null` (about ten `catch` blocks, most without logging); `ladeObject`
  tries the same name three times (zip, plain XML, relative to `user.dir`). The user gets the same "OpenFailed" for
  not found, corrupt and written by a newer version (see commons.xmt, `docs/issues/unknown-version-only-logged.md`).
- A file that is already open in another instance ends in the same message: `CorePlugin.load` returns `false` when it
  does not get the lock.

Found by the architecture review of 2026-12-18.

## Proposal

Let `InputManager` throw specific exceptions or return a result type (not found, unreadable, newer version) that
`AFilePlugin` maps to messages, together with the refused lock; this overlaps `docs/chores/catch-blocks-only-log.md`.

## Acceptance criteria

- The message after a failed load names the reason.
