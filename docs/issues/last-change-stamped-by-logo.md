# Saving and opening a competition with a logo changes its "last changed" date

## Problem

The date of the last change (`LastChange`) is printed in the footer of every printout and PDF export and written by the
XML export. For a competition with a logo it shows the time of the last save or of opening the file instead of the
last edit:

- `OutputManager.speichereWettkampf` copies a competition with a logo and removes the logo from the copy with
  `setProperty(LOGO, null)`; the file therefore holds the time of saving.
- `InputManager.uebernehmeLogo` puts the logo back with `setProperty(LOGO, …)` after loading; the opened competition
  therefore has the time of opening.

`AWettkampf.setProperty` stamps `LastChange` (and the version) on every change. Found by
`VollstaendigesModellSpeichernTest`, which leaves `LastChange` out of its comparison until this is fixed.

## Proposal

Move the logo between the competition and the file without stamping, for example with a package-private or dedicated
method on `AWettkampf` that sets the logo property without `changedNow`. Check `setLogo` and the other technical
`setProperty` calls in the I/O path for the same effect.

## Acceptance criteria

- Saving and loading a competition with a logo keeps `LastChange` unchanged (test).
- `VollstaendigesModellSpeichernTest` compares `LastChange` too.
