# Migrate to flying-saucer 10

`org.xhtmlrenderer:flying-saucer-core` stays on 9.9.5. `version-rules.xml` hides 9.10 to 9.13 and 10.x as incompatible,
so the update check never reports it; the current version is 10.9.0.

A build with 10.9.0 fails in `jauswertung-print` because `RootPanel.relayout()` is now `protected`. It is called twice in
`FirstPagePrintable` and once in `RefereesTableVeryCompactCreator`. Later modules were not compiled, so more may follow.

## Suggested approach

- Replace the `relayout()` calls with public API, or call it from a small subclass of `XHTMLPanel`.
- Compare the printed first page and the very compact referees table before and after; page size and line breaks depend on
  that layout.
- Remove the flying-saucer rule from `version-rules.xml` (also in `../filechooser`, which does not use the library).

## Done when

flying-saucer 10 is in use, both printouts look the same as before, and no version rule hides its updates.
