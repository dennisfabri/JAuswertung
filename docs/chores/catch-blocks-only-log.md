# Catch blocks that only log

## Finding

About 120 catch blocks in about 60 files across almost all modules only log the exception (`log.error(…, e)`, a few at
`debug`/`warn`) and continue. Until 2026-12-19 they called `printStackTrace()`; that call was replaced by logging
without changing what the blocks do.

Many of them swallow the failure: the user gets no feedback that the action failed, and the code continues as if it
succeeded (for example the exporters return `false` without a reason, the checks in `JMissingInputFrame` skip a panel
silently).

`System.out`/`System.err` and `printStackTrace()` remain only where the console output is the purpose: the
command-line tools in `jauswertung-misc`, `AresCmd`, `DPSplitter`, `HttpPostExport` and `io.massexport`. `I18n`
and `ReportBuilder` print stack traces into a string or the bug report on purpose.

## Suggested approach

- Per catch block, decide what it should do (see `AGENTS.md` → *Exceptions* and *Logging*): handle and report the
  failure to the user, propagate it, or keep the log entry at the right level when continuing is correct.
- Work module by module, one commit each.

## Done when

Every catch block that only logs has been decided: it reports the failure, propagates it, or continuing is correct and
the log level says so.
