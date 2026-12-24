# Migration: Separate Domain Logic and UI

The plan for separating domain logic from the Swing UI in small, safe steps. It replaces the former architecture
findings A2 (no application layer), A3 (read model built as Swing table models), A4 (hand-fired change bus) and the
chore about untested live-competition workflows. Unlike the entries in `docs/issues/`, `docs/chores/` and
`docs/architecture/`, this file stays while the migration runs: each step updates its status in the same commit, and
the file is deleted once every step is done. The overall architecture, target picture and other findings are in
[architecture/README.md](architecture/README.md).

## Goal

Done when:

- the workflows of time input, penalties, electronic timing, heat input, heat generation and registration run through
  tested use-case services in `jauswertung-core`;
- plugins no longer change the model directly; they read their widgets, call a service and render the result;
- no widget fires update events, and listeners receive typed events;
- results, heats and statistics come from UI-free report models, and `jauswertung-io` exports without Swing types.

## Why

As of the architecture review of 2026-12-19 (`main` at 722b092d):

- **No application layer.** Use cases such as "enter a time for lane 3 of heat 12", "apply a penalty" or
  "regenerate heats" are implemented inside panels and plugins: they read widgets, validate, mutate
  `ASchwimmer`/`Lauf`, choose reason bits and fire the event. Only 49 of 308 files in the plugin tier have no
  Swing/AWT/jutils-gui import; about 330 `core.get…Wettkampf()` calls and about 200 direct model mutator calls sit there
  (22 of them `setZeit` in 10 files). `CorePlugin` is a partial facade (`addTeilnehmer`, `remove`, `load`, `save`);
  everything else bypasses it. Validation at the field is re-implemented per panel; threading discipline is per call
  site (every background change has to mark itself with `startModelChange()`); another UI (a judges' input
  station, another toolkit) would be a rewrite.
- **Live workflows are untested.** 6,826 of about 7,190 test methods are in `jauswertung-io`.
  `jauswertung-plugins-input` (16,158 lines, 32 tests; `PHeatInputPlugin` 1,433 lines, `PTimeInputPlugin` 1,144),
  `-heats` (4,375 lines, 2 tests; `JNewHeatsWizard` 1,101), `-zusatzwertung` (1,097 lines, none) and
  `elektronischezeit/` (2,304 lines, where timing data enters) are checked by hand only.
- **Hand-fired change bus.** The model announces nothing. About 90 `sendDataUpdateEvent` call sites must remember to
  fire and pick the right bits of 23 reason bits in a `long`; 96 `dataUpdated` listeners decode them. The bits mix
  domain facts (`PENALTY`, `POINTS_CHANGED`) with UI and lifecycle facts (`FILTER_SELECTION`, `STARTUP`). Undo, the
  dirty flag and autosave hang on the same events, so a mutation path that forgets an event leaves no undo step and
  stale views. The dispatch in jutils is tracked in `jutils-legacy/docs/issues/plugin-manager-deadlock.md`.
- **The read model is Swing table models.** Which rows and columns make up a result list, heat list or statistics
  exists only as code producing `JTable` models: `DataTableUtils` (1,911 lines) and `TableHeatUtils` (1,094) in
  `jauswertung-swing`, `StatisticsUtils` (742) in print. Print, CSV, Excel, HTML, PDF, EasyWK and the HTTP server
  consume them; 12 of 53 source files of `jauswertung-io` import Swing, AWT, print or jutils GUI types. Headless use
  pulls in AWT, report content cannot be tested without Swing, and output depends on print-option statics.

## Target

```
 plugins (Swing)          input, editor, checks, heats, print, ...   read widgets -> call service -> render result
 jauswertung-plugins-base plugin infrastructure, SessionPlugin (connects the session to the plugin system)
 jauswertung-core         de.df.jauswertung.core.session      WettkampfSession, ModelChange, ModelLock, ChangeEvents
                          de.df.jauswertung.core.<use case>   Zeiteingabe, Strafvergabe, ...
 jauswertung-io / integr. persistence, exchange formats, timing
 jauswertung-reports      UI-free report models + providers (above data; renderers live in print/io/swing)
 jauswertung-data         model (daten.*) and domain rules
```

- **core** is the application layer: the owner of the current competition (`WettkampfSession`: competition, file name,
  change marking, snapshots for background readers, change publication) and one use-case service per workflow. A use
  case marks the change, applies it through the model and publishes it.
- **data** keeps what is true about a competition independent of a "current" one, of threads and of events: the model
  and domain rules. Domain services such as `Laufeinteilung` or `Wertung` belong there
  ([architecture/domain-services.md](architecture/domain-services.md)), not into core.
- Nothing in `de.df.jauswertung.core..` uses Swing, AWT, printing, jutils GUI/print/plugin or plugin classes.

## Decisions

| Decision | Reason |
| --- | --- |
| Module `jauswertung-core`, package `de.df.jauswertung.core` | Most of `CorePlugin` moves there; "services" would clash with the domain services in data, "app" with the three applications |
| `CorePlugin` → `SessionPlugin`, module `jauswertung-plugins-core` → `jauswertung-plugins-base` | After the move they only connect the session to the plugin system; renamed on this branch so two "cores" never coexist |
| Plugin id `de.df.jauswertung.core` stays | Plugin ids are kept (48 lookups, 54 descriptors, existing installations); typed ids come with the plugin API ([architecture/plugin-api.md](architecture/plugin-api.md)) |
| One package per use case (`core.zeiteingabe`, …) | The use case is the unit of migration and of tests |
| Plugins reach services through the session plugin | No new plugin lookups or dependencies until the plugin API exists |
| Services publish through the port `ChangeEvents`, implemented by the plugin adapter with `sendDataUpdateEvent`; data and additional information (e.g. swimmer and discipline) are passed on, and the panel that made the change is the source (`SessionPlugin.createZeiteingabeService(source)`) | Same reason bits as before; undo merges time changes per swimmer, checks read swimmer and discipline, and panels ignore their own events. Typed events later replace the adapter, not the services |
| Panels become a Passive View before their use case moves: the view only shows values and reports user actions, a presenter without Swing holds the state and the decisions | In the pilot (2.3–2.5) nearly all of the effort went into untangling panels, not into the service; once the decisions sit in a Swing-free presenter, moving them to a service is a move between two classes that unit tests cover |
| `UpdateEventConstants` lives in `core.events` of `jauswertung-core`; the prepared event `EVERYTHING_CHANGED` moved to `UpdateEvents` in `gui.plugins` of the plugin module | Services need the reason bits, but core must not see jutils-plugin. Keeping the old package `de.df.jauswertung.gui` was given up in step 1.7: every package belongs to one module |

## Rules for Every Step

- No change to the file format and no change to the reason bits that are sent; undo, autosave and views keep working.
- Strangler: the new path wraps or delegates; the old path is removed only when its last caller has moved. Every
  intermediate state is releasable.
- Test first (PTDD): pin today's behaviour with a test before moving logic.
- A step that moves logic out of a panel needs that panel as a Passive View first. The conversion is a step of its own
  and a pure refactoring: no change of behaviour, the e2e tests of the screen pass unchanged, and a presenter test
  (plain JUnit, no Swing, no Xvfb) pins its decisions. Only the following step lets the presenter call the service.
- Passive View: the view implements an interface with plain setters and getters for its fields and reports user
  actions to the presenter; it decides nothing. The presenter holds the state of the screen, talks to the model or the
  service and tells the view what to show. Dialogs it needs (such as the record warning) go through the view interface.
- One use case at a time, in the shape of `APrinter<S>`: capture the widgets on the EDT into a record, call the service,
  render the result.
- Each step is a commit that passes `mvn verify`; a step that moves a UI caller also passes `./run-e2e-tests.sh`,
  which works the screens under change (time input, heat input, electronic timing) like a user. A screen it does not
  cover yet gets end-to-end tests in `jauswertung-e2e` before its caller moves.

## Steps

Size as in [architecture/README.md](architecture/README.md): S < 1 day, M 1–3 days, L 1–2 weeks, XL > 2 weeks.

### Phase 0: Safety net

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 0.1 | Save and load the complete model (`VollstaendigesModell`) through `OutputManager`/`InputManager` | S | — | `VollstaendigesModellSpeichernTest`, [last-change-stamped-by-logo](issues/last-change-stamped-by-logo.md) | done |
| 0.2 | ArchUnit and Maven Enforcer rules for `jauswertung-data` | M | — | `ModuleRulesTest`, `enforce-no-ui-libraries` in `jauswertung-data/pom.xml` | done |

### Phase 1: The layer, without moving logic

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 1.1 | Module `jauswertung-core` between io/integrations and `plugins-core` (now `plugins-base`), with an ArchUnit rule for its classes; `Modellaenderung` and `Modellsperre` moved there (now `ModelChange`, `ModelLock`) | S | 0.2 | `jauswertung-core/.../ModuleRulesTest` | done |
| 1.2 | `WettkampfSession` with competition, file name, `ModelChange`, `ModelLock`, `copyWettkampf`; `CorePlugin` (now `SessionPlugin`) delegates to it | M | 1.1 | — | done |
| 1.3 | Port `ChangeEvents`; plugin adapter sends the unchanged reason bits | S | 1.2 | — | done |
| 1.4 | Preferences and clock that the session and the first services need are passed in, not read statically; `ModuleRulesTest` forbids preferences, system properties and beta flags in core, in calls made by core classes themselves (no clock needed yet) | S | 1.2 | [application-context](architecture/application-context.md) (part) | done |
| 1.5 | Rename `CorePlugin` → `SessionPlugin` (plugin id unchanged) | S | 1.2 | — | done |
| 1.6 | Rename module `jauswertung-plugins-core` → `jauswertung-plugins-base` | M | 1.2 | — | done |
| 1.7 | Every package of the main sources belongs to exactly one module: the 8 split packages are resolved, visibility unchanged | M | 1.6 | `PackageOwnershipTest`, [module-boundaries](architecture/module-boundaries.md) (part) | done |

### Phase 2: Pilot `Zeiteingabe`

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 2.1 | Tests that pin today's time entry: which value is stored, which event is sent (`PTimeInputPlugin` around line 910) | S | 1.3 | — | done |
| 2.2 | Service `core.zeiteingabe.ZeiteingabeService`: mark, set time, publish `REASON_POINTS_CHANGED` | S | 2.1 | — | done |
| 2.3 | Move the time entries on the current competition that send `ChangeTime` right away, one file per commit: `PTimeInputPlugin`, `PHeatInputPlugin` (also per round, `setZeit(schwimmer, runde, zeit)`), `ETDLRGStrategy.setTime`. Not this use case: `ResultSelectionUtils` and `MPointGuessingPlugin` (work on copies), `VeranstaltungsUtils` (builds the event-scoring competition), `ETHeatStrategy.setTime` and `ETDLRGStrategy.setTimes` (time and penalty together, step 3.2) | M | 2.2 | `ZeiteingabeComparisonTest` | done |
| 2.4 | Plausibility check in the service as a typed result (`ZeiteingabeService.pruefeZeit` → `ZeitpruefungResult`); the UI only asks (`TimeWarnings.confirmTime`). `JTimeEditor` and `JMeanTimeEditor` moved: they check before storing instead of setting, checking and taking back. Time and heat input ask through the service. Not moved: the digit format of a typed time (seconds below 60) stays in the input field; the start number lookup of the time input is a read for the row display and moves with that panel | M | 2.3 | `JTimeEditorTest`, `JMeanTimeEditorTest` | done |
| 2.5 | Check list (`ZeitenPrueflistePanel` with `ErgebniszeitenStrategy`): times go through `ZeiteingabeService.setZeit` and are reported at once, one event per entry like the other inputs, instead of one event when `JMissingInputFrame` closes; the record check asks through the service. Not moved: registration times (`Meldezeiten`) are not this use case and are still reported when the window closes | S | 2.3 | `PrueflisteE2ETest` | done |

### Phase 2b: Panels of the pilot as Passive View

The three screens of the pilot are converted before any further use case moves; phase 3 starts only when all three
are done. Each is a pure refactoring covered by its e2e tests.

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 2.6 | Check list (`ZeitenPrueflistePanel`): `ZeitenPrueflistePresenter` holds the entries, builds the rows (`ZeitenPrueflisteEntry`) and decides with the strategy `ZeitartStrategy` how a time is taken and when it is asked about; `ZeitartStrategy` no longer shows dialogs. The panel implements `ZeitenPrueflisteView`. Learned for the next screens: every keystroke stores the time at once; the question about a too-fast time comes only when the field is left with a changed text (when to report is a detail of the field, not a decision), and coordination with the surrounding frame (check the other tabs after editing a swimmer) is passed to the presenter as a callback | M | 2.5 | `ZeitenPrueflistePresenterTest`, `PrueflisteE2ETest` | done |
| 2.7 | Time input (`PTimeInputPlugin`): `ZeiteingabePresenter` looks up the start numbers, builds the rows (`ZeiteingabeEntry`) and the status (`ZeiteingabeStatus`), stores times through `ZeiteingabeService`, sets penalties of the selected discipline and asks about too-fast times; the plugin's inner class `ZeiteingabePanel` implements `ZeiteingabeView`, the adapter for `TimeInputListener` passes everything to the presenter. Not moved: `TimeInputListener` (shared with heat input) still sends its own penalty events (step 3.1). Removing all penalties with "#" on the penalty button now updates the row and sends the event at once instead of one EDT turn later | M | 2.6 | `ZeiteingabePresenterTest`, `ZeiteingabeE2ETest` | done |
| 2.8 | Heat input (`PHeatInputPlugin`): `LaufeingabePresenter` offers the heats, builds the lanes (`BahnEntry`), stores times through `ZeiteingabeService` (per discipline, in competitions with heats per round), shows the time limit warning, sets penalties, opens the editors and the Zieleinlauf and asks about too-fast times; the plugin's inner class `LaufeingabePanel` implements `LaufeingabeView` and keeps the moves between lanes and heats, the adapter for `TimeInputListener` passes everything to the presenter. Electronic timing is a window of its own and does not touch the heat input; it moves in step 3.2 | L | 2.6 | `LaufeingabePresenterTest`, `LaufeingabeE2ETest`, `ElektronischeZeitE2ETest` | done |

### Phase 3: Further use cases

Needs all of phase 2b. A use case on a screen not converted yet starts with its own Passive View step.

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 3.1 | `Strafvergabe` (penalties in the presenters of time and heat input; the penalty editor gets its Passive View first) | M | 2.7, 2.8 | — | open |
| 3.2 | Electronic timing (`elektronischezeit/ET*Strategy`) | M | 2.8 | [timing-adapter](architecture/timing-adapter.md) | open |
| 3.3 | Heat input: the remaining model changes of the presenter (`PHeatInputPlugin`) go through services; the decision left in the view moves to `LaufeingabePresenter`: after a mean time on the last lane the Zieleinlauf follows (`LaufeingabeView.oeffneMittelzeit`) | M | 3.1, 3.2 | — | open |
| 3.4 | `Laufeinteilung` (`JNewHeatsWizard` as Passive View first; algorithms in `Laufliste` go to data) | L | 2.8 | [domain-services](architecture/domain-services.md) | open |
| 3.5 | `Meldung` (`addTeilnehmer`/`remove`, editor as Passive View first) | M | 2.8 | — | open |
| 3.6 | ArchUnit: no model mutators called from `..gui.plugins..` | S | 3.1–3.5 | — | open |

### Phase 4: Typed change events

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 4.1 | Only the session and the services send update events; no widget fires them | M | 3.6 | — | open |
| 4.2 | Typed events (at least an `EnumSet` with a typed payload) instead of the bitmask, delivered on the EDT from one place; needs a change of `UpdateEvent` in jutils-plugin | L | 4.1 | — | open |
| 4.3 | Separate "document changed" (undo, dirty, autosave) from "views should refresh" | M | 4.2 | — | open |

### Phase 5: Read side (can run in parallel to phases 2–4)

| # | Step | Size | Needs | Entries | Status |
| --- | --- | --- | --- | --- | --- |
| 5.1 | Module `jauswertung-reports` above data; result list as report model, `CompatibilityTest` snapshots as safety net | L | 0.1 | [static-output-options](chores/static-output-options.md) | open |
| 5.2 | Heat lists and statistics as report models | L | 5.1 | — | open |
| 5.3 | Table models, printables and exporters become renderers; `jauswertung-io` without Swing types | L | 5.2 | [import-export-matrix](architecture/import-export-matrix.md) | open |

## Progress

Count the direct model mutations from `..gui.plugins..` per use case (start: about 200, `setZeit` 22). Each moved caller
lowers the count; step 3.6 makes zero permanent.
