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
| [Background threads read the live competition without coordination](model-read-off-edt.md) | High | M | Autosave, backup, HTTP, `checkAks` and the import wizard read the model off the EDT; torn snapshots or swallowed `ConcurrentModificationException` |
| [The HTTP server delivers a shortened page set when a page fails](http-server-shortened-images.md) | Medium | S | `DataProvider.printToZip` treats a `PrinterException` as the end of the document; the ZIP lacks the remaining results without a hint |
| [A failed load keeps the file lock and gives no reason](failed-load-keeps-lock.md) | Medium | M | `CorePlugin.load` does not release the lock when loading fails; `InputManager` turns every failure into `null` |
| [The HTTP server serves the complete competition file without authentication](http-server-serves-competition-file.md) | Medium | L | `/wettkampf.wk` with all personal data on port 80 of every interface; needs a decision on the default |
| [The XStream allowlist is wider than the model needs](xstream-allowlist-too-wide.md) | Low | S | `java.lang.*`, `java.util.*` and all collections are allowed, also for files fetched over HTTP |
