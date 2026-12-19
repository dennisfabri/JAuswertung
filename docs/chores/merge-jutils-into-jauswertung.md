# jutils-legacy is a separate repository without being a separate library

## Finding

A repository boundary pays for itself when both sides change independently or have different consumers. jutils-legacy
does neither: in 2026 it changed only on days JAuswertung also changed; 380 of 612 JAuswertung main files import it;
the plugin framework, wizard and print modules have JAuswertung as their only consumer (AlphaTiming uses about ten
`jutils-swing` classes, AlphaServer is deprecated). Every cross-cutting change pays for two feature branches, two
commits and an install in between, with the risk of building against the old version; the rule "public classes are
API, prefer adding over changing" freezes code with one caller. Symptoms:
[reproducible-release-build.md](reproducible-release-build.md), stale library tags.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (S1).

## Suggested approach

Move the jutils modules into the JAuswertung reactor with unchanged groupId, artifactIds and packages, history preserved
(subtree merge). Single-consumer modules first (`jutils-plugin`, `jutils-wizard`, `jutils-print`), then io, common,
i18n and swing. What AlphaTiming needs leaves as a small released UI kit first
(`alphatimer/docs/chores/ui-depends-on-jutils-swing.md`). Afterwards the reorganisation of the code
(`jutils-legacy/docs/chores/organise-by-concept.md`) becomes one-repository work.

## Done when

JAuswertung builds jutils in its own reactor, and jutils-legacy is archived (archiving is the user's call).
