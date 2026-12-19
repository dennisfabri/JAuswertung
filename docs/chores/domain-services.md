# Domain behaviour lives in statics and in persisted classes

## Finding

The model is neither rich nor cleanly anemic. `AWettkampf`, `ASchwimmer` and `Laufliste` contain substantial
algorithms (`Laufliste`, 1,845 lines, holds four heat-distribution algorithms as private statics); scoring, search and
competition splitting are static utilities the model calls back into, so `daten` and `util` depend on each other.
38 `*Utils` classes hold 12,239 lines (12.5 % of main code). A new heat-seeding rule means editing a persisted class
whose fields are file format; statics hide dependencies on preferences and beta flags.

[examine-data-util.md](examine-data-util.md) and [daten-outgoing-references.md](daten-outgoing-references.md) classify
the code; this chore gives them the target shape.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A7).

## Suggested approach

Extract services by concept into non-persisted packages of the data module (or a `jauswertung-domain` module):
`Laufeinteilung` with one strategy per format, `Wertung` (already close via `ResultCalculator`),
`Vollstaendigkeit`, queries. Leave thin delegating methods on the model so the file format is untouched. Class by
class, protected by the result and compatibility tests. Works together with
[competition-format-concept.md](competition-format-concept.md).

## Done when

Heat distribution, completeness and queries are services outside the persisted classes, and `daten` no longer calls
into static utilities.
