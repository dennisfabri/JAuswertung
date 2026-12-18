# Live-competition workflows have almost no tests

## Finding

6,826 of about 7,190 test methods are in `jauswertung-io`. The modules used live during a competition have almost
none: `jauswertung-plugins-input` (16,158 lines, 32 tests; `PHeatInputPlugin` 1,433 lines, `PTimeInputPlugin`
1,144), `-heats` (4,375 lines, 2 tests; `JNewHeatsWizard` 1,101), `-akeditor` (3,115 lines, none),
`-zusatzwertung` (1,097 lines, none), `elektronischezeit/` (2,304 lines, where timing data enters). Regressions there
are found by hand. Duplicated championship tests are tracked separately in
`docs/duplication/test-code-duplication.md`.

Found by the architecture review of 2026-12-18.

## Suggested approach

When touching one of these classes, extract the non-Swing decision logic into a class in `data`/`io` and test it
there (as `AGENTS.md` asks). Start with `elektronischezeit`.

## Done when

The decision logic of time input, heat generation and electronic timing is covered by tests outside Swing classes.
