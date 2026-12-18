# Regelwerkseditor

Der Regelwerkseditor dient zum Festlegen der folgenden Punkte:

- Formel zur Punktevergabe
- Anzahl und Namen der Altersklassen
- Anzahl der Disziplinen je Altersklasse (inkl. Festlegung von Rec-Werten und Namen)
- Durchführung einer Zusatzwertung
- Wertung in der Gesamtwertung
- "Disziplinenwertung" und "Disziplinenwertung erfordert Zusatzwertung" (Plätze werden auch für jede einzelne Disziplin vergeben ggf. werden nur Teilnehmer berücksichtigt, die die Zusatzwertung bestanden haben)
- Auswahl von Disziplinen (Teilnehmer müssen nicht alle Disziplinen absolvieren. In diesen Fällen kann festgelegt werden, wie viele Disziplinen mindestens und wie viele maximal geschwommen werden dürfen.)
- Bevorzugte Sortiermethode bei der Lauflistenerstellung

![Regelwerkseditor (Einzel)](aks-einzel.png)
![Regelwerkseditor (Mannschaft)](aks-mannschaft.png)
![Menü: Datei](aks-datei.png)
![Neues Regelwerk anlegen](aks-neu.png)
![Menü: Bearbeiten](aks-bearbeiten.png)

## Registerkarten

- **"Allgemein":** "Beschreibung" des Regelwerks; Name, Kurzname und "Standardpunkte" der Zusatzwertung; unter "Geschlechter" die Bezeichnungen der beiden Geschlechter (groß, klein und kurz geschrieben).
- **"Formel":** die Formel zur Punktevergabe.
- **"Altersklassen":** die Einstellungen jeder Altersklasse (siehe unten).
- **"Start- und Wertungsgruppen":** Startgruppen fassen Altersklassen für die Laufeinteilung zusammen und legen dafür "Sortierung" und "Bahnen rotieren" fest. Wertungsgruppen fassen Altersklassen zu einer gemeinsamen Wertung zusammen und legen dafür "Mehrkampf", "Disziplinenwertung", "Disziplinenwertung erfordert Zusatzwertung" und "Strafe ist Disqualifikation" fest.
- **"Gesamtwertung":** die Einstellungen der Gesamtwertung (siehe unten).

Je Altersklasse stehen folgende Einstellungen zur Verfügung:

- **Wertung:** "Zusatzwertung"; "Strafe ist Disqualifikation" (Strafpunkte führen zur Disqualifikation); "Mehrkampf" (Wertung über die Summe der Disziplinen); "Disziplinenwertung" und "Disziplinenwertung erfordert Zusatzwertung"; "Gesamtwertung" (welche Geschlechter in die Gesamtwertung eingehen); "Wertungsgruppe".
- **Altersgrenzen:** minimales und maximales Alter, bei Mannschaften zusätzlich minimale und maximale Alterssumme.
- **Disziplinenauswahl:** Bei "Auswahl von Disziplinen" müssen Teilnehmer nicht alle Disziplinen absolvieren; festgelegt werden die minimale und maximale Anzahl Disziplinen sowie unter "Gewertete Disziplinen", wie viele der besten Disziplinen in die Wertung eingehen.
- **Laufeinteilung:** "Startgruppe", "Sortierung" und "Bahnen rotieren"; gehört die Altersklasse zu einer Startgruppe, gelten deren Einstellungen.
- **Mannschaftsmitglieder** (nur bei Mannschaften): minimale und maximale Anzahl.
- Darunter folgen die Disziplinen mit Namen und Rec-Werten.

Das Menü "Datei" enthält "Neu", "Öffnen", "Speichern", "Speichern unter", "Vorschau" und "Drucken" (während eines Wettkampfs eingeschränkt, siehe unten).

In der Registerkarte "Altersklassen" wählen Sie die zu bearbeitende Altersklasse in der linken Liste aus. Ihre Einstellungen werden dann im rechten Bereich dargestellt. Die Reihenfolge der Altersklassen ändern Sie per Drag'n'Drop oder über das Kontextmenü (rechte Maustaste) mit "Nach oben" und "Nach unten". Dort finden Sie außerdem "AK einfügen", das eine Kopie der ausgewählten Altersklasse darunter einfügt, und "AK löschen".

## Regelwerkseditor während eines Wettkampfs

Wird der Regelwerkseditor während eines Wettkampfs gestartet, können Sie alle oben genannten Einstellungen ändern. Altersklassen können Sie hinzufügen und umsortieren; die Teilnehmer bleiben dabei ihrer Altersklasse zugeordnet. Eine Altersklasse, für die bereits Teilnehmer eingetragen sind, kann jedoch nicht gelöscht werden. Im Menü "Datei" fehlen "Neu", "Öffnen" und "Speichern"; mit "Speichern unter" können Sie das Regelwerk aber in eine eigene Datei speichern.

Mit "Ok" oder "Übernehmen" bestätigte Änderungen werden beim Schließen des Editors auf den Wettkampf angewendet: Punkte, Platzierungen und Gesamtwertung werden neu berechnet und die Laufliste wird geprüft. Ändern Sie Formel, Disziplinen oder Wertungseinstellungen nach Beginn des Wettkampfs daher nur mit Bedacht, denn auch bereits vorliegende Ergebnisse ändern sich dadurch.

## Gesamtwertung

Darüber hinaus kann festgelegt werden, ob eine Gesamtwertung (eine Bewertung des Erfolgs der einzelnen Gliederungen) durchgeführt werden soll. Dabei stehen folgende Einstellungen zur Verfügung:

- "Gliederung muss an allen Altersklassen teilnehmen": Eine Gliederung, die in der Gesamtwertung aufgeführt werden möchte, muss an allen Altersklassen teilnehmen. Dabei werden nur die Altersklassen berücksichtigt, die mit "Gesamtwertung" markiert sind.
- Gesamtwertungsmodus:
  - "Alle Mannschaften bzw. Teilnehmer werten": Es werden die Punkte aller Teilnehmer zur Gesamtwertung addiert.
  - "Beste Mannschaft bzw. besten Teilnehmer werten (inkl. geblockte Plätze - DM ab 2017)": In jeder Altersklasse wird nur der beste Teilnehmer einer Gliederung gewertet; die Plätze der weiteren Teilnehmer bleiben dabei belegt.
  - "Die besten vier Mannschaften bzw. Teilnehmer werten (inkl. geblockte Plätze)": wie zuvor, aber mit den besten vier Teilnehmern einer Gliederung.
  - "Beste Mannschaft bzw. besten Teilnehmer werten (exkl. geblockte Plätze - DM bis 2016)": wie oben, die Plätze der weiteren Teilnehmer rücken aber nach.
  - "Beste Mannschaft bzw. besten Teilnehmer je Disziplin werten": Je Altersklasse und Disziplin wird jeweils nur der beste Teilnehmer gewertet.
- Punkteanpassung:
  - "Keine Punkteanpassung": Die Punkte werden unverändert übernommen.
  - "Punkte je Altersklasse normieren": Die Punkte jeder Altersklasse werden durch die Anzahl der Disziplinen geteilt. Dadurch werden alle Altersklassen gleich gewichtet.
  - "Punktevergabe nach Platzierung (DM)": Statt der erschwommenen Punkte werden Punkte nach der Platzierung vergeben.
  - "Punkte nach Platzierung je Disziplin": Punkte werden nach der Platzierung in jeder einzelnen Disziplin vergeben. Diese Option steht beim Modus "Beste Mannschaft bzw. besten Teilnehmer werten (exkl. geblockte Plätze - DM bis 2016)" nicht zur Verfügung; die Auswahl wechselt dann auf "Punktevergabe nach Platzierung (DM)".

Auch während eines Wettkampfes können die Altersklassen in einer einzelnen Datei gespeichert werden, so dass diese später wiederverwendet werden können.

![Eigenschaften: Allgemein](aks-eigenschaften-1.png)
![Eigenschaften: Gesamtwertung](aks-eigenschaften-2.png)
