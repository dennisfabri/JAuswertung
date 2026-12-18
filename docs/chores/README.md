# Chores

Planned clean-ups of the code or data model that are not bugs. Each chore is a self-contained file listed in the
table below; once it is done, delete its file and its row here (same rule as `docs/issues/`).

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = the current state loses data or user settings; Medium = it invites bugs (duplicated or
  inconsistent data); Low = only redundancy.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Chore | Severity | Size | Summary |
| --- | --- | --- | --- |
| [The complete model is never saved and loaded in a test](full-model-round-trip.md) | Medium | S | A field of a type outside the XStream allowlist saves fine and gives a file that does not open |
| [Plugin descriptors are only checked at runtime](check-plugin-descriptors.md) | Medium | S | 79 descriptors, dependency ids and string lookups are synced by hand; no test reads them |
| [Two-dimensional selection arrays can mix up their dimensions](check-two-dimensional-selection-arrays.md) | Medium | M | `boolean[][]` age-group/sex selections have no typed layout; check all producers and consumers, then consider a type |
| [Keeping a combo box selection while its items are replaced has no shared method](keep-combo-box-selection.md) | Medium | M | 18 panels refill combo boxes by hand; about ten restore the selection by position, so it jumps when an item is added or removed before it |
| [Missing internationalization keys only show up as raw keys](check-i18n-keys.md) | Medium | M | `I18n` silently falls back to the key; check all ~1,190 literal and 43 computed keys, remove unused ones, consider a test |
| [The release build is not reproducible](reproducible-release-build.md) | Medium | M | SNAPSHOT libraries from `~/.m2`, overwritten release versions, missing tags, stale or no CI in all repositories |
| [Print and export options are static mutable fields](static-output-options.md) | Medium | M | `PrintUtils` and others mirror machine preferences in public statics; output differs per machine, tests depend on order |
| [Live-competition workflows have almost no tests](test-distribution.md) | Medium | L | 95 % of the tests are in `jauswertung-io`; time input, heats and electronic timing have almost none |
| [Model typing is erased](typed-model-access.md) | Medium | L | 457 raw/unchecked suppressions, caller-chosen `getWettkampf()` type, `Hashtable<String,Object>` properties |
| [Stray files in the repository](stray-files.md) | Low | S | `fix` script, `install4j.install4j~`, `BugReportViewer` writing to `../../../../bug.wk` |
| [Review which penalties are printed and how](penalty-list-review.md) | Low | M | Penalty list: which penalties it contains, what a card shows, and a more compact table layout |
| [Replace commons.xmt](replace-commons-xmt.md) | Low | M | Hand-maintained fork of a dead library, pinned to a SNAPSHOT; needs a design decision |
| [Check nrjavaserial](check-nrjavaserial.md) | Low | M | Slowly maintained RXTX fork; evaluate jSerialComm with real hardware |
| [Replace System.out/System.err with logging](replace-system-out-with-logging.md) | Low | M | 118 lines in 34 files print to the console; they reach the log only through the stream redirect, without logger name or level |
| [Module rules are enforced only by convention](enforce-module-rules.md) | Low | M | ArchUnit and Maven Enforcer rules for *Dependency Rules*, after the data module is clean |
| [daten contains classes that are not part of the model](daten-only-model.md) | Low | M | `BugReport`, `ReportBuilder` and three more to check; moving them must keep old files loadable |
| [gui and print in jauswertung-data hold more than data classes](data-gui-print-packages.md) | Low | M | `PenaltyUtils`, `SchwimmerUtils` and `I18n` are utilities; `SchwimmerInfo` to check |
| [Discipline values are stored per gender](discipline-values-per-gender.md) | Low | L | Kept on purpose: `Disziplin` stores name, length and laps per gender although they are always equal |
| [Replace printStackTrace()](replace-printstacktrace.md) | Low | L | 166 `printStackTrace()` calls bypass logging and error handling; often the failure is swallowed |
| [Replace jgoodies-forms](replace-jgoodies-forms.md) | Low | L | Only sporadic releases; 193 files, optional |
| [References from daten to other packages are unreviewed](daten-outgoing-references.md) | Low | L | 31 references from the model to `util`, `gui`, jutils and `java.io`, each to be examined |
| [util in jauswertung-data is not classified](examine-data-util.md) | Low | L | 53 classes in `util` and its subpackages to classify |
| [Exports use Swing table models as their data model](export-without-swing-tables.md) | Low | L | `jauswertung-io` depends on Swing and print through `DataTableUtils`/`ExtendedTableModel` |
