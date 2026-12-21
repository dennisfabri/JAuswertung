# The HTTP server gives no error response when a page or export fails

## Problem

- When creating a page or an export fails, `DataProvider.sendData` (`jauswertung-plugins-httpserver`) throws an
  `IOException`, and `DPRequestHandler.handle` lets it through. HttpCore 5 answers only an `HttpException` thrown by a
  handler with an error status; after an `IOException` it closes the connection. The browser reports a lost connection
  instead of an error of the server.
- `DataProvider.createWettkampfData` ignores the result of `OutputManager.speichereObject`, which logs a failure and
  returns `false`. A failed `/wettkampf.wk` is therefore delivered empty or truncated with status 200. `FetchPlugin`
  (`jauswertung`) then reports that the download failed, but a file saved from the browser is broken without a hint.

Workaround: request the page again, or save the competition in JAuswertung and copy the file.

Found while removing the results as graphics from the HTTP server (2026-12-21).

## Proposal

Let `createWettkampfData` throw an `IOException` when `speichereObject` returns `false`, and let `DPRequestHandler` answer
an `IOException` from creating the data with status 500 and a short page. `DataProducer.writeTo` collects the data in
memory before anything is sent, so the status can still be chosen.

## Acceptance criteria

- A page or export that fails is answered with status 500 (test).
- A `/wettkampf.wk` that cannot be written is answered with status 500, not with status 200 and a broken file (test).
