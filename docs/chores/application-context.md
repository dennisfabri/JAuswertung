# Process-wide static state instead of an application context

## Finding

The working directory, preferences, I18n bundles, beta flags and singletons are reached statically from every layer,
including the model: resources and plugins resolve from `user.dir`; `Utils.getPreferences()` is used in 28 files in
13 modules including data and io; 39 files have `getInstance()`; `AWettkampf.changedNow()` calls
`I18n.getVersion()`, `FormelManager` consults `BetaFeature`. Behaviour depends on the machine and on class
initialisation order ([static-output-options.md](static-output-options.md) is one symptom); headless use (developer
tools, HTTP server, a future CLI) must replicate the desktop environment; tests cannot run two configurations in one JVM.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A10).

## Suggested approach

One `Anwendungskontext` (directories, preferences facade, clock, version) built by the launcher and passed to the
session and services; lower layers receive values, not the facade. Start with data and io, which have few such
accesses. In line with the existing "no new static mutable state" rule.

## Done when

data and io read no preferences, `user.dir`, I18n version or beta flags statically.
