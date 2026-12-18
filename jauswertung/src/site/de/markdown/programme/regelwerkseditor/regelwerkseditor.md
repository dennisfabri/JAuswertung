# Regelwerkseditor

Der Regelwerkseditor dient zum Festlegen der folgenden Punkte:

- Formel zur Punktevergabe
- Anzahl und Namen der Altersklassen
- Anzahl der Disziplinen je Altersklasse (inkl. Festlegung von Rec-Werten und Namen)
- Teilnahme an der Zusatzwertung
- Wertung in der Gesamtwertung
- "Disziplinenwertung" und "Disziplinenwertung erfordert Zusatzwertung" (Plätze werden auch für jede einzelne Disziplin vergeben; ggf. werden nur Teilnehmer berücksichtigt, die die Zusatzwertung bestanden haben)
- Auswahl von Disziplinen (Teilnehmer müssen nicht alle Disziplinen absolvieren. In diesen Fällen kann festgelegt werden, wie viele Disziplinen mindestens und wie viele maximal geschwommen werden dürfen.)
- Bevorzugte Sortiermethode bei der Lauflistenerstellung

## Registerkarten

- **"Allgemein":** "Beschreibung" des Regelwerks; Name, Kurzname und "Standardpunkte" der Zusatzwertung; unter "Geschlechter" die Bezeichnungen der beiden Geschlechter (groß, klein und kurz geschrieben).
- **"Formel":** die Formel zur Punktevergabe.
- **"Altersklassen":** die Einstellungen jeder Altersklasse (siehe unten).
- **"Start- und Wertungsgruppen":** Startgruppen fassen Altersklassen für die Laufeinteilung zusammen und legen dafür "Sortierung" und "Bahnen rotieren" fest. Wertungsgruppen fassen Altersklassen zu einer gemeinsamen Wertung zusammen und legen dafür "Mehrkampf", "Disziplinenwertung", "Disziplinenwertung erfordert Zusatzwertung" und "Strafe ist Disqualifikation" fest.
- **"Gesamtwertung":** die Einstellungen der Gesamtwertung (siehe unten).

![Registerkarte: Allgemein](aks-eigenschaften-1.png)

## Altersklassen

![Regelwerkseditor (Einzel)](aks-einzel.png)
![Regelwerkseditor (Mannschaft)](aks-mannschaft.png)

In der Registerkarte "Altersklassen" wählen Sie die zu bearbeitende Altersklasse in der linken Liste aus. Ihre Einstellungen werden dann im rechten Bereich dargestellt:

- **Wertung:** "Zusatzwertung"; "Strafe ist Disqualifikation" (Strafpunkte führen zur Disqualifikation); "Mehrkampf" (Wertung über die Summe der Disziplinen); "Disziplinenwertung" und "Disziplinenwertung erfordert Zusatzwertung"; "Gesamtwertung" (welche Geschlechter in die Gesamtwertung eingehen); "Wertungsgruppe".
- **Altersgrenzen:** minimales und maximales Alter, bei Mannschaften zusätzlich minimale und maximale Alterssumme.
- **Disziplinenauswahl:** Bei "Auswahl von Disziplinen" müssen Teilnehmer nicht alle Disziplinen absolvieren; festgelegt werden die minimale und maximale Anzahl Disziplinen sowie unter "Gewertete Disziplinen", wie viele der besten Disziplinen in die Wertung eingehen.
- **Laufeinteilung:** "Startgruppe", "Sortierung" und "Bahnen rotieren"; gehört die Altersklasse zu einer Startgruppe, gelten deren Einstellungen.
- **Mannschaftsmitglieder** (nur bei Mannschaften): minimale und maximale Anzahl.
- Darunter folgen die Disziplinen mit Namen und Rec-Werten.

Die Reihenfolge der Altersklassen ändern Sie per Drag'n'Drop oder über das Kontextmenü (rechte Maustaste) mit "Nach oben" und "Nach unten". Dort und im Menü "Bearbeiten" finden Sie außerdem "AK einfügen", das eine Kopie der ausgewählten Altersklasse darunter einfügt, und "AK löschen".

![Menü: Bearbeiten](aks-bearbeiten.png)

## Gesamtwertung

In der Registerkarte "Gesamtwertung" legen Sie mit "Gesamtwertung durchführen" fest, ob eine Gesamtwertung (eine Bewertung des Erfolgs der einzelnen Gliederungen) durchgeführt werden soll. Dabei stehen folgende Einstellungen zur Verfügung:

- "Gliederung muss an allen Altersklassen teilnehmen": Eine Gliederung, die in der Gesamtwertung aufgeführt werden möchte, muss an allen Altersklassen teilnehmen. Dabei werden nur die Altersklassen berücksichtigt, die mit "Gesamtwertung" markiert sind.
- Punkteanpassung:
  - "Keine Punkteanpassung": Die Punkte werden unverändert übernommen.
  - "Punkte je Altersklasse normieren": Die Punkte jeder Altersklasse werden durch die Anzahl der Disziplinen geteilt. Dadurch werden alle Altersklassen gleich gewichtet.
  - "Punktevergabe nach Platzierung (DM)": Statt der erschwommenen Punkte werden Punkte nach der Platzierung vergeben.
  - "Punkte nach Platzierung je Disziplin": Punkte werden nach der Platzierung in jeder einzelnen Disziplin vergeben. Diese Option steht beim Modus "Beste Mannschaft bzw. besten Teilnehmer werten (exkl. geblockte Plätze - DM bis 2016)" nicht zur Verfügung; die Auswahl wechselt dann auf "Punktevergabe nach Platzierung (DM)".
- Gesamtwertungsmodus:
  - "Alle Mannschaften bzw. Teilnehmer werten": Es werden die Punkte aller Teilnehmer zur Gesamtwertung addiert.
  - "Beste Mannschaft bzw. besten Teilnehmer werten (inkl. geblockte Plätze - DM ab 2017)": In jeder Altersklasse wird nur der beste Teilnehmer einer Gliederung gewertet; die Plätze der weiteren Teilnehmer bleiben dabei belegt.
  - "Beste Mannschaft bzw. besten Teilnehmer werten (exkl. geblockte Plätze - DM bis 2016)": In jeder Altersklasse wird nur der beste Teilnehmer einer Gliederung gewertet; die weiteren Teilnehmer werden übergangen, sodass die Teilnehmer anderer Gliederungen nachrücken.
  - "Beste Mannschaft bzw. besten Teilnehmer je Disziplin werten": Je Altersklasse und Disziplin wird jeweils nur der beste Teilnehmer einer Gliederung gewertet.
  - "Die besten vier Mannschaften bzw. Teilnehmer werten (inkl. geblockte Plätze)": In jeder Altersklasse werden die besten vier Teilnehmer einer Gliederung gewertet; die Plätze der weiteren Teilnehmer bleiben belegt.

![Registerkarte: Gesamtwertung](aks-eigenschaften-2.png)

## Menü "Datei"

Das Menü "Datei" enthält "Neu", "Öffnen", "Speichern", "Speichern unter", "Vorschau" und "Drucken". Mit "Neu" wählen Sie im Fenster "Neue Altersklassen" die Vorlage für ein neues Regelwerk.

![Menü: Datei](aks-datei.png)
![Neue Altersklassen](aks-neu.png)

## Regelwerkseditor während eines Wettkampfs

Wird der Regelwerkseditor während eines Wettkampfs gestartet, können Sie alle oben genannten Einstellungen ändern. Altersklassen können Sie hinzufügen und umsortieren; die Teilnehmer bleiben dabei ihrer Altersklasse zugeordnet. Eine Altersklasse, für die bereits Teilnehmer eingetragen sind, kann jedoch nicht gelöscht werden. Im Menü "Datei" fehlen "Neu", "Öffnen" und "Speichern"; mit "Speichern unter" können Sie das Regelwerk aber in eine eigene Datei speichern und später wiederverwenden.

Mit "Ok" oder "Übernehmen" bestätigte Änderungen werden beim Schließen des Editors auf den Wettkampf angewendet: Punkte, Platzierungen und Gesamtwertung werden neu berechnet und die Laufliste wird geprüft. Ändern Sie Formel, Disziplinen oder Wertungseinstellungen nach Beginn des Wettkampfs daher nur mit Bedacht, denn auch bereits vorliegende Ergebnisse ändern sich dadurch.
