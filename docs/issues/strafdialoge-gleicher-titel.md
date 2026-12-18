# Strafdialoge mit gleichem Titel

**Severity:** Low · **Size:** S

## Problem

Die beiden Dialoge zur Vergabe einer Strafe im Strafeneditor heißen beide "Strafpunkteeingabe": der Dialog, der eine
Strafe aus dem Strafenkatalog über ihren Code vergibt, und der Dialog, der nur Strafpunkte vergibt. Anwender können
die beiden Dialoge am Titel nicht unterscheiden, und im Handbuch sehen die Screenshots `strafencode.png` und
`strafpunkte.png` fast gleich aus.

## Ursache

`JPenaltyAdditor` (`jauswertung-plugins-editor/src/main/java/de/df/jauswertung/gui/plugins/editor/JPenaltyAdditor.java:115`)
verwendet denselben Schlüssel `PenaltyPointsInput` wie `JPenaltyPointsAdditor` (`JPenaltyPointsAdditor.java:114`).

## Lösung

`JPenaltyAdditor` einen eigenen Schlüssel geben (z. B. `PenaltyCodeInput=Strafe per Code vergeben`) und danach die
Screenshots `strafencode.png` und `strafpunkte.png` im Handbuch neu aufnehmen.
