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
| [Penalties typed into the time input go to the wrong discipline and can empty the field](time-input-penalty-wrong-discipline.md) | High | S | Wrong discipline unless row and discipline numbers match; a stored time vanishes from the field |
| [The web server answers with an error when the filter matches nobody](http-server-empty-filter-error.md) | Medium | S | Links on the start page lead to status 500 instead of not being offered |
| [Saving and opening a competition with a logo changes its "last changed" date](last-change-stamped-by-logo.md) | Medium | S | Printouts show the time of saving or opening as "Stand" |
| [A long backup path pushes the "…" button out of the options dialog](backup-options-long-path.md) | Low | S | The directory can then only be typed |
| [Headings of columns without values are cut off in the printed results](results-print-cut-headings.md) | Low | M | "100m R…" and "Z…" although the page has room |
