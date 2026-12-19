# There is no rule for versioned contracts

## Finding

Each file format and interface is versioned where it was born, and nothing lists them in one place:

- `.wk` and the other JAuswertung files: per-class version through commons.xmt; a newer file is unmarshalled anyway
  (`commons.xmt/docs/issues/unknown-version-only-logged.md`).
- Legacy heats XML/JSON from AlphaTiming: no version (AlphaTiming's plan: `alphatimer/docs/features/timing-rest-endpoint.md`).
- JAuswertung's own HTTP, JSON and XML exports and uploads: not checked for a version.

There is no place to answer "may I change this field?" except for `.wk`, and two program versions at an event cannot
tell each other they are incompatible.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (S4).

## Suggested approach

A one-page contract catalogue in the workspace `AGENTS.md` with three rules: every contract names its owner module;
every contract carries a format version that the reader checks (rejecting newer); every contract has producer-written
fixtures replayed in the consumer's tests (`HttpTimesSourceTest` is the model). New contracts first.

## Done when

The catalogue exists and every contract JAuswertung produces or reads names its owner and version.
