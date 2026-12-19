# Architecture

Overall architecture of JAuswertung and the libraries it is built from, as of the review of 2026-12-19 (`main` at
722b092d). Each finding is a self-contained file in this folder, listed in the table under *Findings*; this page also holds the
picture they belong to and the order to work in. Once a finding is resolved, delete its file and its row (same rule as
`docs/issues/`) and update the roadmap; when the target picture changes, change this page.

AlphaServer is deprecated and replaced by AlphaTiming, so it is out of scope. Findings whose code belongs to another
project are tracked there (see *Findings in other projects*).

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

| # | Finding | Severity | Size |
| --- | --- | --- | --- |
| A3 | [The read model is Swing table models](export-without-swing-tables.md) | High | L |
| S1 | [jutils-legacy: separate repository, not a separate library](merge-jutils-into-jauswertung.md) | High | L |
| A1 | [The competition variant is not a concept](competition-format-concept.md) | High | XL |
| A2 | [No application or presentation layer](application-layer.md) | High | XL |
| A5 | [Model = file format = undo snapshot (contain it)](contain-persisted-model.md) | Medium | M |
| S3 | [Third-party versions kept in step by hand](shared-bom.md) | Medium | M |
| S4 | [No rule for versioned contracts](contract-catalogue.md) | Medium | M |
| A4 | [Hand-fired global change bus](change-events.md) | Medium | L |
| A6 | [Plugin system is a service locator](plugin-api.md) | Medium | L |
| A7 | [Domain behaviour in statics and persisted classes](domain-services.md) | Medium | L |
| A8 | [Import/export content-by-format matrix](import-export-matrix.md) | Medium | L |
| A9 | [Technical, uneven module boundaries](module-boundaries.md) | Medium | L |
| A10 | [Static process state instead of an application context](application-context.md) | Medium | L |
| A11 | [Timing integration not isolated](timing-adapter.md) | Low | M |
| A12 | [Application variants share their core by mode switch or copy](variant-cores.md) | Low | M |
| S8 | [Architecture rules in prose, copied between repositories](shared-agents-rules.md) | Low | M |

Keep the table ordered by severity, then by size.

- **Severity:** High = the structure blocks important change or causes recurring problems; Medium = ongoing cost to
  change or understand; Low = limited impact.
- **Size:** S = less than a day; M = 1–3 days; L = 1–2 weeks; XL = more than two weeks, a multi-step migration.

### Findings in other projects

- **jutils-legacy** (S6): `docs/chores/organise-by-concept.md`, to be done after
  [merge-jutils-into-jauswertung.md](merge-jutils-into-jauswertung.md).
- **filechooser** (S9): `docs/chores/coordinates.md`.
- **AlphaTiming** (`alphatimer`): the versioned timing contract in `docs/features/timing-rest-endpoint.md` and the
  chores `ui-depends-on-jutils-swing.md`, `javafx-version-mismatch.md`, `names-do-not-match-the-product.md`,
  `agents-md-holds-behaviour-specs.md`, `share-document-file-infrastructure.md`.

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

| Step | What | Size | Needs | Entries |
| --- | --- | --- | --- | --- |
| 1 | Safety net: full-model round trip and golden-XML snapshot | S | — | [full-model-round-trip](../chores/full-model-round-trip.md), [contain-persisted-model](contain-persisted-model.md) |
| 2 | Enforce what already holds: layer order, descriptors | M | — | [enforce-module-rules](../chores/enforce-module-rules.md), [check-plugin-descriptors](../chores/check-plugin-descriptors.md) |
| 3 | Contract catalogue; shared AGENTS rules; workspace BOM | S–M | — | [contract-catalogue](contract-catalogue.md), [shared-agents-rules](shared-agents-rules.md), [shared-bom](shared-bom.md) |
| 4 | `Wettkampfformat`: route all format flags through it | M | 1 | [competition-format-concept](competition-format-concept.md) |
| 5 | Timing adapter with a neutral heat-times model | M | — | [timing-adapter](timing-adapter.md) |
| 6 | Application context; data and io without static process state | M–L | — | [application-context](application-context.md) |
| 7 | Domain services beside the persisted model | L | 1, 4 | [domain-services](domain-services.md), [examine-data-util](../chores/examine-data-util.md), [daten-outgoing-references](../chores/daten-outgoing-references.md) |
| 8 | **Pivot:** `jauswertung-reports`, results first | L | 7 | [export-without-swing-tables](export-without-swing-tables.md), [static-output-options](../chores/static-output-options.md) |
| 9 | **Pivot:** `jauswertung-app` with `WettkampfSession` | L | 6 | [application-layer](application-layer.md); resolves `model-read-off-edt` |
| 10 | Workflows into services one by one (time and heat input, timing, penalties, heats, registration) | XL | 9 | [application-layer](application-layer.md), [test-distribution](../chores/test-distribution.md) |
| 11 | Typed change events | L | 9 | [change-events](change-events.md) |
| 12 | Plugin API, one composition per application, shared document session | L | 9 | [plugin-api](plugin-api.md), [variant-cores](variant-cores.md) |
| 13 | Move jutils into the reactor, then organise it by concept (jutils-legacy chore) | L | 3 | [merge-jutils-into-jauswertung](merge-jutils-into-jauswertung.md) |
| 14 | Import/export: providers and writers; read → validate → apply | L | 8, 10 | [import-export-matrix](import-export-matrix.md) |
| 15 | Re-cut modules | L | 10, 12 | [module-boundaries](module-boundaries.md) |

Steps 1–6 are independent and cheap; steps 8 and 9 are the structural pivots.
