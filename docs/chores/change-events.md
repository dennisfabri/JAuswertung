# Change propagation is a hand-fired global bus

## Finding

The model announces nothing (`AWettkampf.changedNow()` only stamps version and date). About 90
`sendDataUpdateEvent` call sites must remember to fire and pick the right bits of 23 reason bits in a `long`; 96
`dataUpdated` listeners decode them. The taxonomy mixes domain facts (`PENALTY`, `POINTS_CHANGED`) with UI and
lifecycle facts (`FILTER_SELECTION`, `STARTUP`, `FILENAME_CHANGED`). Undo snapshots, the dirty flag and autosave
hang on the same events, so a mutation path that forgets an event leaves no undo step and stale views. Background
changes (imports) have no safe way to publish. The dispatch in jutils is tracked in
`jutils-legacy/docs/issues/plugin-manager-deadlock.md`.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A4).

## Suggested approach

After [application-layer.md](application-layer.md): events are emitted by the session or the use-case services, never
by widgets. Wrap first (services call the existing `sendDataUpdateEvent`), then replace the bitmask with typed change
events (at least an `EnumSet` with a typed payload), delivered on the EDT from one place. Separate "document changed"
(undo, dirty, autosave) from "views should refresh". Needs a change in jutils-plugin's `UpdateEvent`.

## Done when

No widget fires update events, and listeners receive typed events.
