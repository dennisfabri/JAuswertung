# There is no application or presentation layer

## Finding

Use cases such as "enter a time for lane 3 of heat 12", "apply a penalty" or "regenerate heats" are implemented inside
panels and plugins: they read widgets, validate, mutate `ASchwimmer`/`Lauf`, choose reason bits and fire the event.
Only 49 of 308 files in the plugin tier have no Swing/AWT/jutils-gui import; about 330 `core.get…Wettkampf()` calls
and about 200 direct model mutator calls sit there (`PHeatInputPlugin` 1,433 lines, `PTimeInputPlugin` 1,144,
`JNewHeatsWizard` 1,101). `CorePlugin` is a partial facade (`addTeilnehmer`, `remove`, `load`, `save`); everything
else bypasses it.

- Live-event workflows cannot be tested without a GUI ([test-distribution.md](../chores/test-distribution.md)).
- Validation at the field is re-implemented per panel.
- Threading discipline is per call site: every background change has to mark itself with
  `CorePlugin.beginneModellaenderung()`.
- A UI change (another toolkit, an input station for judges) would be a rewrite, not a port.

Found by the overall architecture review of 2026-12-19; listed in [README.md](README.md) (A2).

## Suggested approach

A UI-free module `jauswertung-app` between io and the plugins:

- `WettkampfSession`: the current competition, file name, dirty flag, undo, and the one place that publishes changes
  and gives background readers a snapshot.
- Use-case services per workflow (`Zeiteingabe`, `Strafvergabe`, `Laufeinteilung`, `Meldung`,
  `ElektronischeZeit`) with tests.
- Plugins capture their input into a record, call the service and render the result: the `APrinter<S>` shape.

`CorePlugin` delegates to the session and keeps its API. One workflow at a time, starting with time and heat input and
electronic timing. Prerequisite: [application-context.md](application-context.md).

## Done when

The workflows of time input, heat generation, penalties, registration and electronic timing run through tested
services; plugins no longer mutate the model directly.
