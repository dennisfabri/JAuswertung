# Informationsbereich der Laufliste abgeschnitten

**Severity:** Low · **Size:** S

## Problem

Im Fenster "Laufliste" (Vorbereiten → Laufliste → Bearbeiten) ist die letzte Zeile des Bereichs "Information"
("Bemerkung", "Disziplin") nur halb zu sehen, auch im maximierten Fenster.

## Ursache

`JLauflisteBearbeiten.initComponents()` legt die Zeilen mit `FormLayout` als
`"4dlu,fill:default:grow,4dlu,fill:default,4dlu,fill:default,4dlu"` an. Die bevorzugte Höhe der Tabelle mit allen
Läufen (z.B. 922 px) ist größer als das Fenster. FormLayout gibt `default`-Zeilen dann nur ihre Mindesthöhe statt der
bevorzugten Höhe; der `JCollapsiblePanel` mit den Informationen erhielt im Test 122 px statt 134 px.

## Lösung

Die Zeile des Informationsbereichs (und der Schließen-Knopf) mit `pref` statt `default` anlegen, damit sie immer
ihre bevorzugte Höhe bekommt und nur die Tabelle schrumpft.
