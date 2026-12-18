# Tippfehler "Qualifiktionen berücksichtigen"

**Severity:** Low · **Size:** S

## Problem

Die Option im Laufliste-Assistenten (Schritt "Optionen") heißt "Qualifiktionen berücksichtigen" statt
"Qualifikationen berücksichtigen".

## Ursache

`jauswertung-data/src/main/resources/jauswertung.properties`, Schlüssel `RespectQualifications`.

## Lösung

Den Text des Schlüssels korrigieren. Das Handbuch verwendet bereits die richtige Schreibweise.
