# A failed load keeps the file lock and gives no reason

## Problem

- `CorePlugin.load` acquires a `FileLock` for the file (`getLock(filename)`) and returns `false` when
  `InputManager` returns `null`, without releasing that lock. A later attempt to open the file in the same session
  can then fail as "already open".
- `InputManager` turns every failure into `null` (about ten `catch` blocks, most without logging); `ladeObject`
  tries the same name three times (zip, plain XML, relative to `user.dir`). The user gets the same "OpenFailed" for
  not found, locked, corrupt and written by a newer version (see commons.xmt, `docs/issues/unknown-version-only-logged.md`).
- The lock itself is not effective on Linux and macOS; tracked in jutils-legacy
  (`docs/issues/file-lock-not-a-lock-on-unix.md`).

Found by the architecture review of 2026-12-18.

## Proposal

Release the lock in a `finally` when loading fails (S). Then let `InputManager` throw specific exceptions or return a
result type (not found, unreadable, newer version) that `AFilePlugin` maps to messages; this overlaps
`docs/chores/replace-printstacktrace.md`.

## Acceptance criteria

- After a failed load, the same file can be opened once it is readable (test).
- The message after a failed load names the reason.
