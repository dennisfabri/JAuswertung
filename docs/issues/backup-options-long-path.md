# A long backup path pushes the "…" button out of the options dialog

## Problem

In the options, tab "Sicherung", the column with the directory grows with its text. With a long path the "…" button and the
arrows of the minutes field get no width and disappear, so the directory can only be typed.

`OBackupPlugin.initPanel` (`jauswertung-plugins-file`) gives the text field a `fill:default:grow` column, and the
field's own size follows its text. Found in the UI test run of 2026-12-21.

Workaround: enlarge the dialog or shorten the path.

## Proposal

Give the column a width that does not depend on the text in the field, and let it grow with the dialog. Do not set
preferred sizes on the components.

## Acceptance criteria

- With a path longer than the dialog is wide, the "…" button and the arrows of the minutes field stay visible.
- The field still grows when the dialog is enlarged.
