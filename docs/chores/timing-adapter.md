# The timing integration is not isolated behind an adapter

## Finding

`ITimesSource` is a real port with two adapters (`AresfileTimesSource`, `HttpTimesSource`), but it lives in a GUI
plugin package (`plugins-input/elektronischezeit`) and returns the vendor type `Heat` of `alphatimer-legacy-api`,
which 9 main classes there use directly, including panels and matching strategies (`HeatMatchingMode`).
`jauswertung-ares` contains its own GUI; `jauswertung-io` depends on the `times-extractor` integration. A new timing
source, or AlphaTiming's planned versioned contract (`alphatimer/docs/features/timing-rest-endpoint.md`), would have to
be written inside the input plugin and adapt to a legacy vendor DTO.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A11).

## Suggested approach

A small neutral heat-times model and the `ITimesSource` port in the application layer (or a module of their own),
with one adapter from the legacy API; panels and matching work on the neutral model only. Later a second adapter for
the new contract, so splits, penalties and rounds can arrive.

## Done when

No class outside the adapter imports `alphatimer-legacy-api` types.
