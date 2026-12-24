# The package gui.plugins.core has the same name as the module jauswertung-core

## Problem

`jauswertung-plugins-editor` still has the package `de.df.jauswertung.gui.plugins.core` (6 classes, e.g.
`JResultsSelectionButton`, imported by 6 files). Since the session moved to `jauswertung-core` and `CorePlugin` became
`SessionPlugin`, "core" names two unrelated things again, which the renames of steps 1.5 and 1.6 of
`docs/migration.md` were meant to end.

Found in the review of the changes since `6f65bfa0`.

## Proposal

Rename the package after what its classes do (they are shared editor widgets), keeping `PackageOwnershipTest`
green, and check the plugin descriptors and any reflection or XStream use of the class names before the rename.

## Acceptance criteria

- No package named `core` is left outside `jauswertung-core`.
- Build, `PackageOwnershipTest` and the e2e tests stay green.
