# Third-party versions are kept in step by hand across the workspace

## Finding

30 version properties occur in two or more root POMs of the workspace, and the installer resolves all products into one
class path (`jauswertung-setup`, `enforce-shared-libs` with `requireUpperBoundDeps`). A Jackson, logback or JavaFX
update is an edit in several repositories, and drift is found late — at installer build or at runtime. JavaFX, for
example, differed between alphatimer and filechooser/JAuswertung until it was aligned by hand on 2026-12-19.
Release versions and tags are tracked in [reproducible-release-build.md](../chores/reproducible-release-build.md).

Found by the overall architecture review of 2026-12-19; listed in [README.md](README.md) (S3).

## Suggested approach

One small `workspace-bom` (third-party and plugin versions) imported by every root POM; the update tooling
(`version-rules.xml`, update picker) runs on the BOM. One property group at a time.

## Done when

Shared third-party and plugin versions are defined once.
