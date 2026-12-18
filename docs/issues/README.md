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
| [Saving overwrites the file in place](save-not-atomic.md) | High | S | `speichereObject` truncates the target before writing; a failed save destroys the last good file, autosave and backup ignore the failure |
| [Background threads read the live competition without coordination](model-read-off-edt.md) | High | M | Autosave, backup, HTTP, `checkAks` and the import wizard read the model off the EDT; torn snapshots or swallowed `ConcurrentModificationException` |
| [A failed load keeps the file lock and gives no reason](failed-load-keeps-lock.md) | Medium | M | `CorePlugin.load` does not release the lock when loading fails; `InputManager` turns every failure into `null` |
| [The HTTP server serves the complete competition file without authentication](http-server-serves-competition-file.md) | Medium | L | `/wettkampf.wk` with all personal data on port 80 of every interface; needs a decision on the default |
| [The XStream allowlist is wider than the model needs](xstream-allowlist-too-wide.md) | Low | S | `java.lang.*`, `java.util.*` and all collections are allowed, also for files fetched over HTTP |
