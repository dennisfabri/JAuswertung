# The complete model is never saved and loaded in a test

## Finding

`VollstaendigesModell` (`jauswertung-data/src/test`) builds every model class but is only used by
`VollstaendigesModellKopieTest`. `jauswertung-data` publishes no test-jar, so `jauswertung-io` cannot use it.
XStream permissions are checked only when reading: a new field of a type outside the allowlist (e.g. `java.time.*`, a
record in `util`) is saved without complaint and gives a file that does not open. `CompatibilityTest` only covers what
the yearly fixtures contain.

Found by the architecture review of 2026-12-18.

## Suggested approach

Publish a test-jar from `jauswertung-data` (or move the builder into a small test-support module) and add an io test:
build the complete model, save it, load it, compare.

A golden-XML snapshot of the same model makes every change of the file shape a visible diff
([contain-persisted-model.md](../architecture/contain-persisted-model.md)).

## Done when

A test saves and loads the complete model through `OutputManager`/`InputManager`.
