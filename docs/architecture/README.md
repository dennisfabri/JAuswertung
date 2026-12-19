# Architecture

Overall architecture of JAuswertung and the libraries it is built from, as of the review of 2026-12-19 (`main` at
722b092d). The findings are filed as chores; this page holds the picture they belong to and the order to work in. When a
chore is done, delete it as usual and update the roadmap here; when the target picture changes, change this page.

AlphaServer is deprecated and replaced by AlphaTiming, so it is out of scope. AlphaTiming's own findings are in
`alphatimer/docs/` (chores and the feature `timing-rest-endpoint.md`).

## Current state

```
 apps        jauswertung (launcher/dispatcher, depends on jteams + veranstaltungswertung)   jteams   veranstaltungswertung
                 composition = descriptor directory under user.dir + Maven classpath
 plugins     input (81 files) print heats importexport file httpserver upload zusatzwertung ...   akeditor
                 114 imports of concrete CorePlugin, string lookups + casts
             plugins-editor        plugins-core (CorePlugin: current AWettkampf, load/save)
                 global bus: 90 send sites -> 96 listeners, 23 reason bits
 integr.     ares   web   dp-extensions   times-extractor
 io          InputManager/OutputManager (XStream), 9 exporters, 4 importers, portal
 print       printables, PrintUtils, StatisticsUtils
 swing       Swing helpers + DataTableUtils + TableHeatUtils (the read model) + bootstrap
 data        daten.* (persisted model, commons.xmt migrations)   util.* (scoring, search, statics)
 libraries   jutils-legacy (plugin, swing, print, wizard, ...)   commons.xmt   filechooser   alphatimer-legacy-api
```

- The Maven layering holds and has no cycles. Inside it, about 300 UI classes edit one shared object graph
  (`AWettkampf`) directly; static utility classes do the domain work; a hand-maintained global bus announces changes.
- There is no application or presentation layer. The plugin framework composes the UI shell and three application
  variants but is not a module boundary.
- The domain classes are the `.wk` file format, by documented decision.
- jutils-legacy is, in practice, JAuswertung's lower layers held in another repository.

## Architectural drivers

| Driver | How well the structure serves it |
| --- | --- |
| `.wk` files open after years | good (yearly fixtures, `CompatibilityTest`, `migrateN`) |
| Correct results at a live event | partial (scoring tested; time entry, heats, timing in Swing classes almost untested) |
| Offline, single-user desktop robustness | good |
| New rulebooks and competition formats | poor |
| Timing integration grows (splits, penalties, rounds) | poor |
| One developer, long product life | partial (concepts spread over many modules and two repositories) |
| Ageing UI technology | poor (logic in the widgets) |
| Reproducible releases | poor |

## Keep

The in-memory whole-competition model with whole-file save; the compatibility regime; scoring behind `Formel` with
`ResultCalculator`; `APrinter<S>` (capture on the EDT, create in the background) as the pattern to generalise;
`ITimesSource` as a port; undo by deep copy; Swing and the plugin shell for menus and panels; filechooser as its own
library; the process boundary to AlphaTiming.

## Findings

| # | Finding | Review severity | Size | Chore |
| --- | --- | --- | --- | --- |
| A1 | The competition variant is not a concept | High | XL | [competition-format-concept](../chores/competition-format-concept.md) |
| A2 | No application or presentation layer | High | XL | [application-layer](../chores/application-layer.md) |
| A3 | The read model is Swing table models | High | L | [export-without-swing-tables](../chores/export-without-swing-tables.md) |
| S1 | jutils-legacy: separate repository, not a separate library | High | L | [merge-jutils-into-jauswertung](../chores/merge-jutils-into-jauswertung.md) |
| A4 | Hand-fired global change bus | Medium | L | [change-events](../chores/change-events.md) |
| A5 | Model = file format = undo snapshot (contain it) | Medium | M | [contain-persisted-model](../chores/contain-persisted-model.md) |
| A6 | Plugin system is a service locator | Medium | L | [plugin-api](../chores/plugin-api.md) |
| A7 | Domain behaviour in statics and persisted classes | Medium | L | [domain-services](../chores/domain-services.md) |
| A8 | Import/export content-by-format matrix | Medium | L | [import-export-matrix](../chores/import-export-matrix.md) |
| A9 | Technical, uneven module boundaries | Medium | L | [module-boundaries](../chores/module-boundaries.md) |
| A10 | Static process state instead of an application context | Medium | L | [application-context](../chores/application-context.md) |
| S3 | Third-party versions kept in step by hand | Medium | M | [shared-bom](../chores/shared-bom.md) |
| S4 | No rule for versioned contracts | Medium | M | [contract-catalogue](../chores/contract-catalogue.md) |
| S6 | jutils-legacy not organised by concept | Medium | L | `jutils-legacy/docs/chores/organise-by-concept.md` |
| A11 | Timing integration not isolated | Low | M | [timing-adapter](../chores/timing-adapter.md) |
| A12 | Application variants share their core by mode switch or copy | Low | M | [variant-cores](../chores/variant-cores.md) |
| S8 | Architecture rules in prose, copied between repositories | Low | M | [shared-agents-rules](../chores/shared-agents-rules.md) |
| S9 | Coordinates carry history | Low | S | `filechooser/docs/chores/coordinates.md` |

Review severity: High = the structure blocks important change or causes recurring problems; Medium = ongoing cost to
change or understand; Low = limited impact. Size: S < 1 day, M 1–3 days, L 1–2 weeks, XL > 2 weeks. The chore tables
rate the same entries on their own scale.

## Target (2–3 years)

```
 distribution   launcher/dispatcher + installer
 apps           jauswertung | jteams | veranstaltungswertung        one explicit plugin composition each
 ui (Swing)     capability modules: eingabe, zeitnahme-ui, laeufe, druck, pruefungen, import-export, ...
 plugin-api     interfaces + typed ids (session, editor, warnings, options), typed change events
 app            WettkampfSession (owner of the competition, dirty flag, undo, change publication, snapshots)
                use-case services (Zeiteingabe, Strafen, Laufeinteilung, Meldung, Zeitnahme port, Import)
                Anwendungskontext (directories, preferences, clock)
 adapters       persistence (XStream + migration engine) | exchange formats | ares | timing sources | upload | http
 reports        UI-free report models (Ergebnisliste, Laufliste, Statistik, ...) + providers
 domain         daten.* (persisted, frozen shape) + services: Wertung, Laufeinteilung, Wettkampfformat
 platform       former jutils (plugin framework, wizard, print pipeline) in the same reactor
 shared         filechooser, UI kit (with AlphaTiming), workspace-bom, timing contract owned by AlphaTiming
```

Dependencies point downward; Swing appears only in ui, print rendering and the Swing helpers. A new competition format
is a `Wettkampfformat` plus strategies, a new export format one writer, a new timing source one adapter, a new
application variant one composition.

## Roadmap

| Step | What | Size | Needs | Chores |
| --- | --- | --- | --- | --- |
| 1 | Safety net: full-model round trip and golden-XML snapshot | S | — | [full-model-round-trip](../chores/full-model-round-trip.md), [contain-persisted-model](../chores/contain-persisted-model.md) |
| 2 | Enforce what already holds: layer order, descriptors | M | — | [enforce-module-rules](../chores/enforce-module-rules.md), [check-plugin-descriptors](../chores/check-plugin-descriptors.md) |
| 3 | Contract catalogue; shared AGENTS rules; workspace BOM | S–M | — | [contract-catalogue](../chores/contract-catalogue.md), [shared-agents-rules](../chores/shared-agents-rules.md), [shared-bom](../chores/shared-bom.md) |
| 4 | `Wettkampfformat`: route all format flags through it | M | 1 | [competition-format-concept](../chores/competition-format-concept.md) |
| 5 | Timing adapter with a neutral heat-times model | M | — | [timing-adapter](../chores/timing-adapter.md) |
| 6 | Application context; data and io without static process state | M–L | — | [application-context](../chores/application-context.md) |
| 7 | Domain services beside the persisted model | L | 1, 4 | [domain-services](../chores/domain-services.md), [examine-data-util](../chores/examine-data-util.md), [daten-outgoing-references](../chores/daten-outgoing-references.md) |
| 8 | **Pivot:** `jauswertung-reports`, results first | L | 7 | [export-without-swing-tables](../chores/export-without-swing-tables.md), [static-output-options](../chores/static-output-options.md) |
| 9 | **Pivot:** `jauswertung-app` with `WettkampfSession` | L | 6 | [application-layer](../chores/application-layer.md); resolves `model-read-off-edt` |
| 10 | Workflows into services one by one (time and heat input, timing, penalties, heats, registration) | XL | 9 | [application-layer](../chores/application-layer.md), [test-distribution](../chores/test-distribution.md) |
| 11 | Typed change events | L | 9 | [change-events](../chores/change-events.md) |
| 12 | Plugin API, one composition per application, shared document session | L | 9 | [plugin-api](../chores/plugin-api.md), [variant-cores](../chores/variant-cores.md) |
| 13 | Move jutils into the reactor, then organise it by concept | L | 3 | [merge-jutils-into-jauswertung](../chores/merge-jutils-into-jauswertung.md), `jutils-legacy/docs/chores/organise-by-concept.md` |
| 14 | Import/export: providers and writers; read → validate → apply | L | 8, 10 | [import-export-matrix](../chores/import-export-matrix.md) |
| 15 | Re-cut modules | L | 10, 12 | [module-boundaries](../chores/module-boundaries.md) |

Steps 1–6 are independent and cheap; steps 8 and 9 are the structural pivots.
