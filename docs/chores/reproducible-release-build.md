# The release build is not reproducible

## Finding

- JAuswertung 19.0.0 depends on `filechooser 1.0.0-SNAPSHOT`, `commons-xmt 1.2.1-SNAPSHOT` and
  `alphatiming 1.0.0-SNAPSHOT` (`pom.xml`), resolved from whatever branch was installed into `~/.m2` last.
- jutils-legacy and AlphaServer carry the release version 19.0.0 but are installed over themselves from any branch.
  `alphaserver.version` is defined as `${jutils.version}`, tying two unrelated repositories together.
- Tags of jutils-legacy and AlphaServer stop at v16.2.3 (JAuswertung is tagged up to v18.1.1); filechooser has no tags;
  commons.xmt has a tag named `1.2.1-SNAPSHOT`.
- CI: JAuswertung, AlphaServer and alphatimer have no workflow; commons.xmt builds with JDK 11, jutils-legacy and
  filechooser with JDK 21 against POMs that need Java 25; jutils-legacy's workflow is manual only; filechooser's sets
  `USENAME` instead of `USERNAME`. `maven-repo` was last committed in 2020.

An installer cannot be rebuilt from a tag, because the library state it was built with is recorded nowhere.
Already tracked part: [replace-commons-xmt.md](replace-commons-xmt.md) (SNAPSHOT pin).

Found by the architecture review of 2026-12-18.

## Suggested approach

- Release-version and tag every library when a JAuswertung release is cut; `-SNAPSHOT` in between.
- Maven Enforcer `requireReleaseDeps` in the `setup` profile; record the sibling commits in the build info.
- Give `alphaserver.version` its own value.
- One CI job that runs `../build-dependencies.sh` and `mvn verify` on JDK 25; fix or remove the stale workflows.

## Done when

A release tag of JAuswertung names library versions that are tagged too, and the `setup` build refuses SNAPSHOTs.
