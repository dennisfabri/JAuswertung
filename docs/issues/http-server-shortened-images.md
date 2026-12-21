# The HTTP server delivers a shortened page set when a page fails

## Problem

`DataProvider.printToZip` (`jauswertung-plugins-httpserver`) prints the results page by page into the ZIP files
`/images-<width>x<height>.zip`, which the index page offers as "results as graphics". When a page throws a
`PrinterException`, it is logged and treated as `NO_SUCH_PAGE`: the loop ends and the ZIP is closed with the pages
before it. The server answers with status 200, so the results of the remaining age groups are missing without any hint for the
reader.

The results are a `MultiplePrintable` (`PrintUtils.getResultsPrintable`). In jutils-legacy it passes a failed page on as
a `PrinterException` instead of ending the document, a `RuntimeException` included, so all these failures end up in this
`catch` block.

Workaround: print the results, or export them as PDF.

Found while fixing the print path in jutils-legacy (2026-12-21).

## Proposal

Let `printToZip` throw an `IOException` with the `PrinterException` as its cause, as the other exports in
`DataProvider` do. `DataProducer.writeTo` collects the data in memory before anything is sent, so the request can still
fail as a whole.

## Acceptance criteria

- A printable that throws on page 2 makes `printToZip` fail instead of delivering a ZIP with one page (test).
- The request is answered with an error, not with status 200 and a partial ZIP.
