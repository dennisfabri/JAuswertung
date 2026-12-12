# Compact heat arrangement logs an exception for every partly filled heat

`TableHeatUtils.buildLaufeinteilungKompakt` (`jauswertung-swing`, `:876`) fills the last rows of a heat that has
fewer participants than lanes with `new SchwimmerInfo(null, new String[0])` (`:906`, `:918`). The loop that
collects the heat numbers per discipline then calls `getLauf(y)` on these placeholders (`:949`), which throws
`ArrayIndexOutOfBoundsException: Index 0 out of bounds for length 0`. The catch block (`:954`) calls
`printStackTrace()` and continues, so the printout is correct, but every partly filled heat writes a full stack
trace into the log (`System.err` is redirected to SLF4J). Printing or previewing the compact heat arrangement
("Laufeinteilung kompakt") of a normal competition produces a series of these traces that look like real failures.
`checkLaufeinteilungKompaktTabellen` (`:1005`) walks the same structure and catches the exception silently.

## Done when

The heat numbers are collected without calling `getLauf` beyond `getLaufCount()` (or the placeholders are skipped),
the `try`/`catch` and `printStackTrace()` are gone, and printing the compact heat arrangement of a competition with
a partly filled heat logs no exception.
