# Plugin descriptors are only checked at runtime

## Finding

The plugin descriptors in `jauswertung-files/src/main/resources/plugins*` (57 + 14 + 8), their `<dependency>` elements
and the POM dependencies of `jauswertung`, `jteams` and `jauswertung-veranstaltungswertung` are kept in sync by hand.
Plugins are looked up by string id and cast (`getFeature(` in 54 files, 46 × `"de.df.jauswertung.core"` cast to
`CorePlugin`). A renamed class or a forgotten dependency fails only at startup, or when the plugin is first used; a
missing mandatory dependency ends in an unrelated NPE (jutils-legacy,
`docs/issues/missing-plugin-dependency-npe.md`). No test reads the descriptors.

Found by the architecture review of 2026-12-18.

## Suggested approach

One parameterized test per application module: for each descriptor the class loads, every `<dependency>` id exists,
and the ids the plugin looks up are declared. Later, typed lookup constants instead of string ids.

## Done when

A wrong class name or dependency id in a descriptor fails the build.
