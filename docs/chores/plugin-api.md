# The plugin system is a service locator, not a module boundary

## Finding

Plugins assemble menus, panels and the three application variants well, but they are not a modularity boundary:

- 114 imports of the concrete `CorePlugin`, 20 of `FEditorPlugin`; 46 `getFeature("de.df.jauswertung.core")` casts.
- Plugins compile against each other's classes (print → input, input → akeditor and web).
- Composition is declared three times: descriptor, `<dependency>`, Maven
  ([check-plugin-descriptors.md](check-plugin-descriptors.md) treats the symptom).
- There are no extension points where the domain varies: formulas, exporters, importers, checks and printers are
  hard-coded singletons.
- Plugins are discovered from `user.dir` although installer and classpath are fixed.

A plugin cannot be replaced or tested alone, and a new application variant (an input station, a results viewer) means
copying a descriptor directory and finding transitive class dependencies at runtime.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A6).

## Suggested approach

- A small `jauswertung-plugin-api` with interfaces for what plugins need from each other (session, editor, warnings,
  options) and typed ids as constants; about 10 distinct ids are looked up.
- One explicit composition per application (a list in code or one manifest per app), from which descriptors are
  generated or checked.
- Decide whether dynamic discovery from `user.dir` is still needed; static composition removes a failure class.

Prerequisite: [application-layer.md](application-layer.md) (the session is the main interface).

## Done when

Plugins depend on the plugin API instead of on other plugins' classes, and each application's composition is declared
once.
