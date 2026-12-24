# Open Issues

Open findings from code work that are not fixed yet. Each issue is a self-contained file; once it is fixed and
verified, delete the file and its row here (see `AGENTS.md` → *docs/issues/*). Keep this README with its table even
when no issues are open.

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = wrong results or lost/corrupted data; Medium = a feature fails or misleads, with a workaround;
  Low = no user-visible effect, or only inconvenience.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Issue | Severity | Size | Summary |
| --- | --- | --- | --- |
| [The web server answers with an error when the filter matches nobody](http-server-empty-filter-error.md) | Medium | S | Links on the start page lead to status 500 instead of not being offered |
| [Saving and opening a competition with a logo changes its "last changed" date](last-change-stamped-by-logo.md) | Medium | S | Printouts show the time of saving or opening as "Stand" |
| [The mean time cannot be entered in the heat input of competitions with heats](heat-input-mean-time-finals.md) | Medium | M | "m" does nothing in finals; the mean time editor only knows disciplines, not rounds |
| [The heat input checks a round's time against the time of the discipline](heat-input-time-check-finals.md) | Low | S | No effect today, because no heat-based scoring is checked against the record |
| [OK in the time editor does nothing when the time is unchanged](time-editor-ok-unchanged-stays-open.md) | Low | S | The dialog stays open without feedback; the mean-time editor closes |
| [The check list of registration times checks the result time against the record](registration-times-check-uses-result-time.md) | Low | S | A fast registration time is not asked about; a fast result time is asked about again |
| [A long backup path pushes the "…" button out of the options dialog](backup-options-long-path.md) | Low | S | The directory can then only be typed |
| [SessionPluginAdapterTest depends on the user preferences and changes process-wide properties](session-plugin-adapter-test-environment.md) | Low | S | Reads the real preferences of the machine; safe only while tests run one at a time |
| [A time input test pins unrelated feature lookups](time-input-test-pins-feature-lookups.md) | Low | S | The test fails when the plugins look up features differently, not when an invalid time is reported |
| [Time input tests wait for a fixed number of EDT turns](tests-count-edt-turns.md) | Low | S | One more invokeLater in the input chain makes them fail without a clear reason |
| [Headings of columns without values are cut off in the printed results](results-print-cut-headings.md) | Low | M | "100m R…" and "Z…" although the page has room |
| [WettkampfSession accepts any competition for a mode, loads without marking a change and is not thread-safe](wettkampf-session-unchecked-state.md) | Low | M | No effect today; the first services that use the session from other threads can trip over it |
| [The package gui.plugins.core has the same name as the module jauswertung-core](plugins-core-package-name.md) | Low | M | Two different "core"s after the renames that were meant to avoid this |
