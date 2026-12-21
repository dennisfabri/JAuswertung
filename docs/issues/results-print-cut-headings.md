# Headings of columns without values are cut off in the printed results

## Problem

In the printed results of age groups with six disciplines, headings above columns without times are cut off: "100m R…",
"200m S…", and on some pages "Zeit" becomes "Z…". It is the same in the preview and in the PDF. The table does not always use the
full width of the page, so there would be room. The full names of the disciplines are listed above the table.

Seen on pages 5 to 12 of the results of the 2026 compatibility competition `Einzel.wk` without a filter, with the DLRG font
(UI test run of 2026-12-21).

The cause has not been investigated. One candidate is `JTableUtils.setPreferredCellSizes` and `setPreferredCellWidths`
(`jutils-swing`): they consider a column's own heading, but not the heading of the group (the discipline) above several
columns.

## Proposal

Find out where the widths are set for the print. Then make the columns of a discipline together at least as wide as the
discipline's heading, and each column as wide as its own, as long as the table fits on the page.

## Acceptance criteria

- The results of `Einzel.wk` are printed without a shortened "Zeit", and discipline headings are shortened only when the table
  would otherwise not fit on the page.
- Tables that already use the full width are printed as before.
