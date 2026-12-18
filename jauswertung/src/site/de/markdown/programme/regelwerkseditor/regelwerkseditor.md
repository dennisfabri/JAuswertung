# Regelwerkseditor

Der Regelwerkseditor dient zum Festlegen der folgenden Punkte:

- Formel zur Punktevergabe
- Anzahl und Namen der Altersklassen
- Anzahl der Disziplinen je Altersklasse (inkl. Festlegung von Rec-Werten und Namen)
- Durchführung einer Zusatzwertung
- Wertung in der Gesamtwertung
- Einzelwertung ggf. mit Zusatzwertung (Plätze werden auch für jede einzelne Disziplin vergeben ggf. werden nur Teilnehmer berücksichtigt, die die Zusatzwertung bestanden haben)
- Auswahl von Disziplinen (Teilnehmer müssen nicht alle Disziplinen absolvieren. In diesen Fällen kann festgelegt werden, wie viele Disziplinen mindestens und wie viele maximal geschwommen werden dürfen.)
- Bevorzugte Sortiermethode bei der Lauflistenerstellung

![Regelwerkseditor (Einzel)](aks-einzel.png)
![Regelwerkseditor (Mannschaft)](aks-mannschaft.png)
![Menü: Datei](aks-datei.png)
![Neues Regelwerk anlegen](aks-neu.png)
![Menü: Bearbeiten](aks-bearbeiten.png)

Die zu bearbeitende Altersklasse kann in der linken Liste ausgewählt werden. Ihre Einstellungen werden dann im rechten Bereich dargestellt. Mittels Drag'n'Drop können Sie die Reihenfolge der Altersklassen ändern und darüber hinaus steht Ihnen ein Kontextmenü (rechte Maustaste) mit weiteren Funktionen wie z.B. dem Hinzufügen einer neuen Altersklasse zur Verfügung.

## Regelwerkseditor während eines Wettkampfs

Wird der Regelwerkseditor während der Auswertung eines Wettkampfes gestartet, können nur die folgenden Werte geändert werden:

- Formel zur Punktevergabe
- Name der Altersklassen
- Anzahl, Name und Rec-Werte der Disziplinen
- Teilnahme an der Zusatzwertung
- Wertung in der Gesamtwertung
- Einzelwertung ggf. mit Zusatzwertung (Plätze werden auch für jede einzelne Disziplin vergeben ggf. werden nur Teilnehmer berücksichtigt, die die Zusatzwertung bestanden haben)
- Auswahl von Disziplinen (Teilnehmer müssen nicht alle Disziplinen absolvieren. In diesen Fällen kann festgelegt werden, wie viele Disziplinen mindestens und wie viele maximal geschwommen werden dürfen.)
- Bevorzugte Sortiermethode bei der Lauflistenerstellung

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
  - "Punkte nach Platzierung je Disziplin": Punkte werden nach der Platzierung in jeder einzelnen Disziplin vergeben.

Auch während eines Wettkampfes können die Altersklassen in einer einzelnen Datei gespeichert werden, so dass diese später wiederverwendet werden können.

![Eigenschaften: Allgemein](aks-eigenschaften-1.png)
![Eigenschaften: Gesamtwertung](aks-eigenschaften-2.png)
