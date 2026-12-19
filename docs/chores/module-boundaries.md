# Module boundaries are technical and uneven

## Finding

- `jauswertung-plugins-input` has 81 files in 17 packages (timing, referees, certificates, registration, properties,
  filters, admission, doping, …).
- Five modules have one to three classes (`dp-extensions` 1, `tipoftheday` 1, `undoredo` 1, `upload` 2, `info` 3).
- `jauswertung-swing` holds the application bootstrap and the read model; `jauswertung-io` the native format, six
  exchange formats, the portal and HTTP helpers.
- A capability such as "heats" spans data, swing (`TableHeatUtils`), print, io, `plugins-heats`, `plugins-input`
  and `plugins-print`.
- 8 split packages (`gui.plugins` in 10 modules, `gui.util` in 8) make a class's module unguessable.

Module-level reasoning ("what can this change affect?") is weak, and build rules
([enforce-module-rules.md](enforce-module-rules.md)) can only enforce the layer order.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A9).

## Suggested approach

No reshuffle for its own sake. Let the missing modules (`reports`, `app`, `plugin-api`) come from their chores;
split `plugins-input` along its packages into three or four capability modules (time and heat input; electronic
timing; referees, certificates and documents; competition settings); fold the one-class modules into neighbours; give
each module a unique package root. Pure moves, no file-format impact outside `daten`.

## Done when

No module has fewer than a handful of classes or more than one capability, and no package is split across modules.
