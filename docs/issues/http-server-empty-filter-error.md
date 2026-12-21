# The web server answers with an error when the filter matches nobody

## Problem

If the active output filter ("Ausgabefilter") matches no participant, the start page of the web server still offers all
exports, but some of them answer with status 500 and "Die Seite konnte nicht erstellt werden." instead of a file. In the UI
test run of 2026-12-21 these were the PDFs of Meldungen, Ergebnisse, Zusatzwertungsergebnisse and Weitermeldung, and the Excel
file of Zusatzwertungsergebnisse. The log holds `Export failed` without a cause. The CSV files contain only their header.

`ExportManager.isEnabled` (`jauswertung-io`) checks the whole competition, while `ExportManager.export` works on
`CompetitionUtils.getFilteredInstance`, which is empty here. This cause was found by reading the code.

Workaround: set the filter to "- Kein Filter -".

## Proposal

Let `isEnabled` check the same filtered competition that `export` uses for the respective type (heat lists and start cards
are exported unfiltered). The start page then offers no link, and the address is answered with status 404. Check the other
callers of `isEnabled` (export wizard) for the same effect.

## Acceptance criteria

- With a filter that matches nobody, no export linked on the start page is answered with status 500 (test).
- Without a filter, and with one that matches participants, the same exports are offered as before.
