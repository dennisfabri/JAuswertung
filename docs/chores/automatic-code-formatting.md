# Code formatting and import order are not checked

Formatting and import order depend on the IDE of whoever writes the code. No formatter configuration is in the
repository:

- `.idea` and `.settings` are ignored (`.gitignore`); IntelliJ refers to a local scheme `MyDefault`, Eclipse
  keeps its formatter settings per workspace.
- No POM has a formatter or import plugin (Spotless, formatter-maven-plugin, impsort) or Checkstyle.
- The documented rules (line length 120, wrapping of Javadoc) are kept by hand. Code written outside an IDE, such as
  by agents, is not formatted at all; examples are lines over 120 characters (`JElektronischeZeit.java:76`) and
  imports out of order in new tests.

## Points to decide

- **Tool:** Spotless (Eclipse JDT formatter with an exported profile, or palantir-java-format) or
  formatter-maven-plugin plus impsort-maven-plugin. The formatter profile is committed and shared by IntelliJ and
  Eclipse.
- **Import order:** static imports first, then `java`, `javax`, other libraries, `de.df` — or the order the
  chosen formatter uses; unused imports are removed.
- **Check or apply:** `check` in `mvn verify` fails the build on unformatted code; `apply` only on demand.
- **Introduction:** one commit per module that only reformats, listed in `.git-blame-ignore-revs`, so `git blame`
  stays useful. Open branches have to be rebased onto it, so it is done when few branches are open.
- **Sibling projects** (jutils-legacy, alphatimer, …) can take over the same profile later.

## Done when

The formatter profile and import order are in the repository, the build checks them, and the code base is formatted
once.
