# JAuswertung

Die Benutzeroberfläche von JAuswertung teilt sich in vier Bereiche:

- Die Menüs
- Die obere Knopfleiste
- Die linken Knopfleisten
- Die Eingabebereiche

Über die linken Knopfleisten können Sie auswählen, welche Eingaben Sie gerade durchführen wollen. Die rechts daneben liegenden Eingabebereiche werden dann entsprechend umgestellt. Die obere Knopfleiste (direkt über den linken Knopfleisten und den Eingabebereichen) dient dazu, häufig genutzte Funktionen der Menüs direkt zugänglich zu machen. Alle weiteren Funktionen sind über die Menüs zu erreichen.

![JAuswertung](jauswertung.png)

## Die Menüs

![Menüs](menu.png)

JAuswertung bietet sieben Menüs:

- "Datei": Laden, Speichern, Import, Export, Drucken und Eigenschaften des Wettkampfs
- "Bearbeiten": Rückgängig und Wiederherstellen
- "Vorbereiten": Funktionen vor dem Wettkampf, z.B. Meldezeiten, Zulassung, Laufliste, Regelwerk und Kampfrichter
- "Durchführen": Funktionen während des Wettkampfs, z.B. Ablauf, Kontrollen, elektronische Zeitnahme und Urkunden
- "Information": Strafenkatalog, Strafenliste, Statistiken und Laufpräsentation
- "Extras": die Optionen von JAuswertung
- "?": Hilfe, Tipps und Informationen über JAuswertung

### Das Menü: Datei

![Menü: Datei](menu-datei.png)

#### Neu, Öffnen, Speichern, Speichern unter...

![Neuen Wettkampf erstellen](neuer-wettkampf.png)

Über den Menüpunkt "Neu" können Sie einen neuen Wettkampf erstellen. Es öffnet sich ein Fenster, wie es in Abbildung "Neuen Wettkampf erstellen" dargestellt ist. Wählen Sie einfach die Art von Wettkampf, die Sie durchführen möchten. Sie haben dabei die Wahl zwischen Einzel- und Mannschaftswettkämpfen. Benutzerdefinierte Wettkämpfe können ebenfalls erstellt werden, dazu können über die Knöpfe "Benutzerdefiniert" mit dem Regelwerkseditor erstellte Dateien geladen werden. Über die Menüpunkte "Öffnen", "Speichern" und "Speichern unter ..." stehen die üblichen Funktionen zur Verfügung.

#### Importieren, Exportieren, Automatische Sicherungskopie speichern

Sie können verschiedene Daten importieren bzw. exportieren. Ein Assistent begleitet den Vorgang und bietet die zur Verfügung stehenden Möglichkeiten an.

- Importiert werden können Meldungen, Mannschaftsmitglieder, Kampfrichter und Zusatzwertungspunkte aus Excel- und CSV-Dateien. Meldungen, Aktualisierungen der Meldung, Starter und Mannschaftsmitglieder lassen sich außerdem aus einer JSON-Datei des Wettkampfportals übernehmen (Format "Wettkampfportal"), Laufzeiten aus EasyWK.
- Exportiert werden können Meldungen, Laufliste, Laufübersicht, Startkarten, Ergebnisse, Zusatzwertungsergebnisse, Protokoll, Kampfrichter, Strafenkatalog, Mannschaftsmitglieder, Schnellste Zeiten und weitere Daten in mindestens eins der Formate HTML, CSV, XML, Excel oder PDF. Mannschaftsmitglieder können zusätzlich als "Meldedatei" (.wkmm) für JTeams, Laufzeiten für EasyWK und Zeiten als JSON exportiert werden.

**Hinweis:** Sie können auch alle Informationen, die Sie aus JAuswertung drucken können, als PDF-Datei speichern. Nutzen Sie dazu im Druckbereich die Vorschaufunktion. Während die Vorschau angezeigt wird, steht dort auch ein Knopf "Speichern" zur Verfügung, der die Vorschau als PDF-Datei speichert.

![Daten](importieren-daten.png)

**Details zum Import** Beim Import von Tabellen in JAuswertung müssen einige Bedingungen erfüllt sein. Verwenden Sie zum Import von Meldungen am besten die offiziellen Vorlagen, die Sie auf [dennisfabri.de](https://www.dennisfabri.de) finden.

**Was wird importiert?** Enthält eine Tabelle mehr als ein Tabellenblatt, so werden die Daten aller Blätter importiert. Tabellenblätter, die nicht den Ansprüchen genügen werden ignoriert.

**Wie kann ich Probleme beim Import vermeiden?** Tabellen sollten keine verbundenen Zellen und keine Formeln enthalten. Die erste Zeile einer Tabelle darf nicht leer sein.

**Wie muss eine importierbare Tabelle aufgebaut sein?** Die erste Zeile der Tabelle wird als Überschrift interpretiert. Dabei werden die folgenden Texte erkannt: "Startnummer", "S#", "#" und "sn" (für Startnummer), "Name" (bei Einzelwettkämpfen "Vorname" und "Nachname"), "Gliederung", "Altersklasse", "Geschlecht", "Meldepunkte" oder "Punkte" (auch "Meldepunkte A" bzw. "Punkte A"), "Außer Konkurrenz" oder "a.K." sowie "Disziplinen" (für die Wahl der Disziplinen). Es wird erwartet, dass jede Zeile in der Tabelle genau einem Teilnehmer entspricht. Dabei wird davon ausgegangen, dass z.B. in der Spalte mit dem Titel "Name" die Namen der Mannschaften aufgeführt sind. Die Tabelle darf beliebig viele Spalten enthalten; Spalten deren Titel JAuswertung unbekannt ist, werden einfach ignoriert. Beachten Sie aber, dass die Felder "Name" (bzw. "Vorname" und "Nachname"), "Gliederung", "Altersklasse" und "Geschlecht" Pflichtfelder sind. Fehlt eines dieser Felder, kann JAuswertung die Tabelle nicht importieren.

**Hinweis:** Es werden nur Excel-Dateien ab der Version 97 unterstützt. Dateien älterer Versionen müssen zuerst in einem neueren Format gespeichert werden.

**Hinweis:** Beachten Sie bitte ebenfalls, dass nach dem Regelwerk in der offenen Altersklasse eine Wahlmöglichkeit bei den Disziplinen besteht. In diesem Fall ist auch die Festlegung der Disziplinen beim Import Pflicht. Wie die Disziplinen festgelegt werden können, ist im nächsten Abschnitt beschrieben.

**Welche zusätzlichen Informationen können importiert werden?**
Darüber hinaus können für die jeweiligen Disziplinen Zeiten gemeldet werden, die bei der Lauflistenerstellung berücksichtigt werden können. Dazu müssen Sie nur für jede Disziplin eine Spalte anlegen, deren Titel der Name der Disziplin ist. Dort können Sie dann die Zeit im Format "m:ss,00" (also Minuten:Sekunden,hundertstel) eintragen. Nach dem Regelwerk von 2007 darf die Offene Altersklasse ihre Disziplinen wählen. Diese Informationen können ebenfalls importiert werden. Ist in einer Spalte einer Disziplin keine Meldezeit angegeben, so wird der Teilnehmer hier nicht gemeldet. Können Sie keine Zeit angeben genügt ein "+" zur Meldung des Teilnehmers.

![Daten](exportieren-daten.png)

**Automatische Sicherungskopie speichern** Die Option "Automatische Sicherungskopie speichern" speichert die aktuelle Datei alle 5 Minuten. Dabei wird der aktuelle Name der Datei um "-autosave" erweitert. Heißt Ihr Wettkampf "BezMei06.wk" (".wk" ist die Endung, die von JAuswertung für Wettkämpfe benutzt wird), wird alle 5 Minuten eine Datei unter dem Namen "BezMei06-autosave.wk" gespeichert. Wurde eine Datei neu erstellt und noch nicht gespeichert, ist automatisches Speichern nicht möglich! Die Option ist standardmäßig eingeschaltet und wirkt nur bei Wettkampfdateien mit der Endung ".wk".

##### Drucken

Das Drucken ist in JAuswertung über eine der linken Knopfleisten verfügbar. Dies ist notwendig, da JAuswertung wesentlich mehr Druckmöglichkeiten bietet als die meisten anderen Programme. Da aber ein Menüpunkt "Drucken" an dieser Stelle erwartet wird, ist dieser hier eingefügt, und wechselt auf die entsprechende Druckansicht.

##### Eigenschaften

Über diesen Menüpunkt können verschiedene Angaben zum Wettkampf wie z.B. Name, Ort und Datum eingetragen werden, die für ein Protokoll benötigt werden. Einige Angaben wie z.B. der Name des Wettkampfs werden auch im Titel der Ergebnisse aufgeführt. Diese Angaben werden für das Protokoll benötigt.

Die Eingaben der Registerkarten "Wettkampf" und "Veranstaltungsort" enthalten strukturierte Informationen zum Wettkampf. Darüber hinaus werden die Felder "Name", "Ort" und "Datum" auf alle Seiten gedruckt. Die Registerkarte "Informationsseite" enthält ein Feld zur freien Texteingabe. Diese Informationen können über "Informationsseite" gedruckt werden. Für das Deckblatt des Protokolls können Sie über die Registerkarte "Logo" ein Veranstaltungslogo auswählen.

![Wettkampf](eigenschaften-wettkampf.png)
![Veranstaltungsort](eigenschaften-veranstaltungsort.png)
![Infoseite](eigenschaften-infoseite.png)
![Logo](eigenschaften-logo.png)

Die Registerkarte "Live-Upload" enthält die Zugangsdaten, mit denen JAuswertung Ergebnisse während des Wettkampfs veröffentlicht:

- **ISC Ergebnisse:** Wettkampf Id, EDVNummer und Authentifizierungsschlüssel für das Hochladen ins ISC. Der Authentifizierungsschlüssel wird nicht in der Wettkampfdatei, sondern nur auf dem jeweiligen Rechner gespeichert und muss auf jedem Rechner neu eingegeben werden. So kann die Wettkampfdatei weitergegeben werden, ohne die Zugangsdaten zu enthalten.
- **competitions.dlrg.net:** Upload-Id und Index für die Ergebnisseite auf competitions.dlrg.net.
- Der Upload selbst wird über den Upload-Knopf in der [oberen Knopfleiste](#Die_obere_Knopfleiste) ein- und ausgeschaltet.

![Live-Upload](eigenschaften-live-upload.png)

##### Zuletzt genutzte Dateien

In der Liste der zuletzt genutzten Dateien, werden die acht letzten geöffneten bzw. gespeicherten Dateien angezeigt. Durch einen Mausklick werden diese direkt geladen.

##### Beenden

Über diesen Menüpunkt wird JAuswertung beendet. Dies kann je nach Betriebssystem auch über das "X" in der rechten oberen Ecke des Hauptfensters geschehen. Wurden seit dem letzten Speichern Daten geändert, erfolgt eine Sicherheitsabfrage.

### Das Menü: Bearbeiten

Das Menü "Bearbeiten" enthält die Funktionen "Rückgängig" und "Wiederherstellen".

![Menü: Bearbeiten](menu-bearbeiten.png)

#### Rückgängig und Wiederherstellen

Über den Punkt "Rückgängig" können Sie jeweils die letzte Änderung zurücknehmen. Durch mehrfaches Auswählen dieses Punkts können Sie auch mehrere Schritte zurückgehen. Sollten Sie einmal einen Schritt zu weit zurück gegangen sein, können Sie diesen Schritt über den Menüpunkt "Wiederherstellen" wieder herstellen. Es ist auch möglich mehrere Schritte wiederherzustellen.

### Das Menü: Vorbereiten

Dieses Menü enthält Funktionen zur Vorbereitung eines Wettkampfs. Teilweise werden die Funktionen auch während eines Wettkampfs noch benötigt.

#### Meldezeiten

![Meldezeiten](meldezeiten.png)

Meldezeiten werden zur gerechteren Einteilung der Läufe benötigt. Wenn Sie also eine Laufliste mit der Sortierung "Nach gemeldeten Zeiten (je Disziplin)" erstellen wollen, sollten Sie zuerst hier die entsprechenden Meldezeiten eingeben.

Im oberen Bereich des Fensters können Sie die Altersklasse und das Geschlecht für die Eingabe wählen. Im Hauptbereich werden dann alle Teilnehmer dieser Auswahl mit den Meldezeiten jeder Disziplin angezeigt. Sind für Teilnehmer einzelne Disziplinen deaktiviert, so nimmt der Teilnehmer an diesen Disziplinen nicht teil.

#### Meldepunkte schätzen

![Meldepunkte schätzen](meldepunkte-schaetzen.png)

Über diesen Menüpunkt können Sie Meldepunkte auf der Basis gemeldeter Zeiten schätzen lassen. Dabei wird allen Teilnehmern die Punktzahl zugewiesen, die sie mit diesen Zeiten (ohne Zusatzwertung und Punkteabzüge) erhalten würden.

**Hinweis:** Sind bereits Meldepunkte gesetzt, werden diese beibehalten.

#### Zulassung

![Menü: Zulassung](zulassung-menu.png)

Die Zulassung hat 3 Unterpunkte:

- **Neu:** führt die Zulassung mit einem Assistenten durch.
- **Zulassung zurücksetzen:** setzt alle Teilnehmer, deren Zulassung nicht von Hand festgelegt wurde, wieder auf "offen". Gesetzte Teilnehmer sind davon nicht betroffen.
- **Nicht qualifizierte entfernen:** löscht alle Teilnehmer, die nicht qualifiziert sind.

![Zulassung: Assistent](zulassung-neu.png)

Der Assistent führt durch die folgenden Seiten:

- "Qualifizierte übernehmen": Bereits qualifizierte Teilnehmer (Qualifiziert und Direkt) werden übernommen, auch wenn sie nach den aktuellen Einstellungen nicht mehr qualifiziert wären.
- "Gemeldete Punkte": nach welchen Meldepunkten die Zulassung erfolgt.
- "Meldungen mit Protokoll bevorzugen": Teilnehmer, deren Punkte mit Protokoll gemeldet wurden, werden bevorzugt.
- "Zulassungszahlen festlegen": die Anzahl der Startplätze, entweder für alle Altersklassen gemeinsam oder je Altersklasse. Leere Felder lassen alle Teilnehmer zu.
- "Direktqualifizierte festlegen": je Altersklasse und Qualifikationsgliederung die Anzahl der Direktqualifizierten, z.B. für Bezirks- oder Landesmeister.
- "Nachrücker festlegen": je Altersklasse die Anzahl der Nachrücker, die bei Abmeldungen nachrücken können.
- "Zulassungsergebnis": zeigt je Altersklasse, wie viele Teilnehmer zugelassen, nicht zugelassen und davon Nachrücker sind.

Mit dem Punkt "Neu" kann über einen Assistenten eine neue Zulassung durchgeführt werden. Teilnehmer, die bereits als gesetzt markiert werden, werden dadurch nicht verändert. Die restlichen Teilnehmer werden auf der Basis der Einstellungen als Direktqualifiziert (z.B. für Landesmeister), Punkte (Nachrücker nach Punkten) und nicht qualifiziert gesetzt.

Wird keine Zulassung durchgeführt, sind alle Teilnehmer auf "offen" gesetzt. Die Zulassung kann auch für jeden Teilnehmer einzeln gesetzt werden. Dafür steht die Funktion "Bearbeiten" z.B. unter Meldungen zur Verfügung.

#### Laufliste

Über diesen Menüpunkt können Lauflisten erstellt und verwaltet werden. Dazu stehen Ihnen die folgenden Funktionen zur Verfügung:

Der Unterpunkt "Neu" erstellt automatisch eine neue Liste, in der alle Teilnehmer bzw. Mannschaften berücksichtigt werden. Sie werden durch einen Assistenten durch die Erstellung der Liste begleitet und können die Einstellungen Ihren Wünschen anpassen:

- Schritt 1: Allgemeine Einstellungen
  - Festlegung der Anzahl der Bahnen des Schwimmbeckens
  - Nummer des ersten Laufs
- Schritt 2: Art der Erstellung
  - Hier können Sie wählen, ob Sie den Assistenten fortsetzen und eine Laufliste automatisch erstellen wollen oder ob Sie eine leere Laufliste erstellen wollen, in der Sie die Läufe selbst einteilen.
- Schritt 3: Bahnenauswahl
  - Hier können Sie für jede Disziplin festlegen, welche Bahnen genutzt werden sollen. In einigen Schwimmbädern kann es aus baulichen Gründen nötig sein, z.B. bei der Disziplin "50m Retten" wegen ungleicher Beckentiefe auf eine Bahn zu verzichten.
- Schritt 4: Reihenfolge der Altersklassen und Disziplinen
  - In diesem Schritt können Sie festlegen welche Disziplinen und welche Altersklassen in welcher Reihenfolge geschwommen werden sollen. Die Standardreihenfolge soll allen Teilnehmern einen möglichst großen Abstand zwischen zwei Starts ermöglichen.
  - "Automatisch" verwendet die Standardreihenfolge.
  - "Einteilung in Blöcke" teilt die Altersklassen in Blöcke ein, die ihre Disziplinen getrennt voneinander schwimmen. Die Altersklassen werden mit der Maus verschoben; über einen Rechtsklick werden Blockwechsel eingefügt oder gelöscht.
  - "Detaillierte Einteilung" legt die Reihenfolge der Disziplinen über alle Altersklassen frei fest; die Einträge werden mit der Maus an die gewünschte Stelle gezogen.
- Schritt 5: Sortierung der Teilnehmer je Altersklasse
  - Dieser Schritt legt fest, wie die Teilnehmer innerhalb einer Altersklasse auf die Läufe verteilt werden. Die Punkte "Zufällig", "Zufällig je Disziplin", "Gliederung in gleiche Läufe" und "Gliederung in unterschiedliche Läufe" bieten sich vor allem für Freundschaftswettkämpfe an, während "Nach gemeldeten Punkten", "Nach gemeldeten Zeiten (je Disziplin)" und "Nach Regelwerksvorgabe sortieren" besonders für Meisterschaften geeignet sind. Für internationale Wettkämpfe gibt es zusätzlich Sortierungen nach dem ILS-Regelwerk für Pool und Freiwasser (jeweils mit Vorläufen und Finals oder nur Vorläufe).
- Schritt 6: Meldepunkte
  - Hinweis: Dieser Schritt wird nur angezeigt, wenn in Schritt 5 "Nach gemeldeten Punkten" ausgewählt wurde.
  - In diesem Schritt kann festgelegt werden, nach welchen Meldepunkten die Einteilung erfolgen soll.
- Schritt 7: Optionen
  - Durch "Fast leere Läufe am Ende von Altersklassen vermeiden" werden fast leere "langsamste" Läufe durch Teilnehmer aus dem "zweitlangsamsten" Lauf aufgefüllt. **Beispiel:** Gäbe es also z.B. einen Lauf mit 1 Teilnehmer und der nächst bessere Lauf würde 5 Teilnehmer enthalten, so werden zwei Läufe mit 3 Teilnehmern erstellt.
    - "Schnellste Läufe nicht anpassen": Der schnellste Lauf wird dabei nicht verändert, selbst wenn es in der Altersklasse nur zwei Läufe gibt und der zweite sehr leer ist.
  - Über "Gemischte Läufe" wird ggf. der letzte männliche und weibliche Lauf zusammengelegt, sofern dadurch ein Lauf gespart werden kann.
    - "Gemischte Läufe zu Beginn der Altersklasse": Gemischte Läufe werden vor den weiblichen Läufen angelegt; sonst stehen sie zwischen den weiblichen und den männlichen Läufen.
    - "Wenn möglich aufeinanderfolgende Läufe zusammenfassen" überprüft nach der eigentlichen Erstellung der Liste, ob Läufe, die aufeinanderfolgen, zusammengefasst werden können. Dabei wird nicht berücksichtigt, ob die Läufe die gleiche Disziplin oder Altersklasse enthalten.
  - "Bahnen rotieren" ermöglicht es eine fairere Laufliste zu erstellen, da die Teilnehmer bei jeder Disziplin auf andere Bahnen verteilt werden und so möglichst niemand durch Randbahnen benachteiligt wird. Bei den Sortierungen "Nach Regelwerksvorgabe sortieren", "Nach gemeldeten Zeiten (je Disziplin)", "Zufällig je Disziplin" und den ILS-Sortierungen steht die Option nicht zur Verfügung.
  - "Teilnehmer außer Konkurrenz vor normalen Teilnehmern eintragen" trennt die außer Konkurrenz startenden Teilnehmer vom restlichen Starterfeld. Diese Option hat keinen Einfluss auf "Gemischte Läufe". Darüber hinaus werden die Teilnehmer nicht strikt getrennt, sondern nur entsprechend sortiert. Ist der letzte Lauf der Teilnehmer, die nicht außer Konkurrenz starten, nicht voll besetzt, wird er durch die ersten außer Konkurrenz Startenden aufgefüllt.
  - "Qualifikationen berücksichtigen": Es werden nur zugelassene Teilnehmer bzw. Mannschaften eingeteilt (siehe [Zulassung](#Zulassung)). Die Option steht erst zur Verfügung, wenn kein Teilnehmer mehr die Zulassung "offen" hat.

**Hinweis 1:** Bei der Sortieroption "Nach Regelwerksvorgabe sortieren" werden die Altersklassen nach der jeweiligen Vorgabe des eingegebenen Regelwerks durchgeführt. Diese können Sie im Regelwerkseditor ändern.

![Schritt 1: Allgemeine Einstellungen](laufliste-neu-1.png)
![Schritt 2: Laufliste erstellen oder nur eine leere anlegen?](laufliste-neu-2.png)
![Schritt 3: Benutzbare Bahnen wählen](laufliste-neu-3.png)
![Schritt 4: Reihenfolge der Disziplinen wählen](laufliste-neu-4.png)
![Schritt 5: Sortierung festlegen](laufliste-neu-5.png)
![Schritt 7: Optionen](laufliste-neu-6.png)

Über den Unterpunkt "Bearbeiten" wird die aktuelle Liste angezeigt. Wurden seit der Erstellung der Liste weitere Teilnehmer oder Mannschaften eingetragen, erscheinen diese im rechten Teil - der sogenannten "Warteliste". Den Hauptteil des Fensters nimmt die eigentliche Liste ein, die in Tabellenform dargestellt ist. Die erste Spalte ist mit "#" beschriftet und enthält die Laufnummer. Die Spalten "AK" und "Disziplin" enthalten den Namen der entsprechenden Altersklasse bzw. der geschwommenen Disziplin. Dabei gilt für die Altersklasse, dass hier der Name der Altersklasse inklusive Geschlecht angezeigt wird. Starten die Teilnehmer einer Altersklasse in einem Lauf gemischt, so steht hier der Name der Altersklasse gefolgt von "gemischt". Starten in einem Lauf unterschiedliche Altersklassen steht hier nur "Gemischt". Entsprechend gilt dies für die Spalte "Disziplin", sobald unterschiedliche Disziplinen geschwommen werden, steht hier "Gemischt". Die restlichen Spalten stehen für die Nummer der Bahn und dort sind die entsprechenden Teilnehmer bzw. Mannschaften eingetragen.

![Laufliste mit Kontextmenü](laufliste-bearbeiten.png)
![Menü](laufliste-bearbeiten-menu.png)

Durch einen einfachen Klick auf einen Teilnehmer werden dessen Informationen am unteren Fensterrand dargestellt. Durch einen Doppelklick auf einen Teilnehmer in der Liste wird er auf die Warteliste gesetzt und aus der Liste entfernt. Durch einen Doppelklick auf ein leeres Feld der Liste wird der ausgewählte Teilnehmer der Warteliste in die Liste eingetragen und aus der Warteliste entfernt. Sie können die Listen wahlweise auch mittels Drag'n'Drop verändern. Ziehen Sie hierzu den Teilnehmer bzw. die Mannschaft einfach an die gewünschte Stelle. Durch einen rechten Mausklick auf ein Feld in der Laufliste öffnet sich ein Kontextmenü. Wenn Sie auf einen Teilnehmer geklickt haben, können Sie diesen über den Punkt "Entfernen" aus der Laufliste entfernen. Mit "Lauf oben einfügen" bzw. "Lauf unten einfügen" fügen Sie einen Lauf oberhalb bzw. unterhalb des aktuellen Laufs ein, mit "Lauf löschen" löschen Sie den aktuellen Lauf. "Laufnummern setzen" fragt nach einer neuen Nummer für den aktuellen Lauf und nummeriert die folgenden Läufe ab dort fortlaufend.

Über den Unterpunkt "Anzeigen" kann die aktuelle Laufliste angezeigt werden. Der Aufbau des Fensters entspricht dem bei der Bearbeitung; es fehlt lediglich die Warteliste und eine Bearbeitung ist nicht möglich. So können Sie sicherstellen, dass Sie nicht versehentlich die Laufliste modifizieren.

Über den Unterpunkt "Sperren" kann die Bearbeitung und die Neuerstellung unterbunden werden. Damit ist eine versehentliche Änderung der Listen nicht möglich.

#### Regelwerk

Über diesen Menüpunkt können Sie die Altersklassen Ihres Wettkampfs bearbeiten. Beachten Sie aber, dass Sie während eines Wettkampfs keine Altersklassen erstellen bzw. löschen können, und dass die Anzahl der Disziplinen nicht geändert werden kann. Darüber hinaus können Sie weitere Einstellungen zum Regelwerk durchführen. Weitere Informationen zum Regelwerkseditor finden Sie im Kapitel [Regelwerkseditor](../regelwerkseditor/regelwerkseditor.html).

#### Grenzwerte

Über diesen Menüpunkt können Grenzwerte wie Rekorde oder Mindestzeiten gepflegt werden.

![Menü: Grenzwerte](grenzwerte-menu.png)

- **Bearbeiten:** öffnet den Editor für die Grenzwerte. Jede Liste von Grenzwerten hat einen Namen, ein Kürzel und eine Grenzart:
  - **Mindestzeit (Obergrenze):** Die Zeit muss diesen Wert erreichen oder unterbieten, z.B. für die Qualifikation zu einer Meisterschaft.
  - **Rekord (Untergrenze):** Eine schnellere Zeit bricht den Grenzwert, z.B. einen Rekord.
- Für jede Zeile werden Disziplin, Zeit, Alter (von/bis), Altersklasse und Geschlecht festgelegt. Neue Listen und Zeilen werden über das Kontextmenü (rechte Maustaste) hinzugefügt.
- Im Beispiel sind die Rec-Werte der AK Offen als Rekord (Untergrenze) eingetragen.
- Grenzwerte können importiert und exportiert werden, so dass sie in anderen Wettkämpfen wiederverwendet werden können.
- **Überprüfen:** prüft alle eingegebenen Zeiten gegen die Grenzwerte und zeigt die Zeiten, die einen Grenzwert verletzen. Der Punkt ist erst aktiv, wenn Grenzwerte eingegeben wurden.
- Gedruckt werden die Grenzwerte und die erreichten Zeiten über "Drucken" → "Ergebnisse" → "Grenzwerte".

![Grenzwerte bearbeiten](grenzwerte-bearbeiten.png)

#### Kampfrichter

![Kampfrichtervorgabe wählen](kampfrichter-neu.png)
![Kampfrichterverwaltung](kampfrichter.png)
![Menü](kampfrichter-menu.png)

Mit der Kampfrichterverwaltung können Kampfrichter auf die verschiedenen Positionen eingeteilt werden. Die Positionen entsprechen denen des aktuellen DLRG-Regelwerks. Sie können je nach Wettkampf die Anforderungen an die Kampfrichter festlegen. So gelten z.B. für Bezirksmeisterschaften geringere Anforderungen als für die Landesmeisterschaften. Die Einteilung der Kampfrichter kann einzeln gedruckt werden, ist aber auch Bestandteil des Protokolls.

**Tipp:** Sie können die Einteilung der Kampfrichter auch speichern und in einem anderen Wettkampf laden. Damit müssen Sie die Kampfrichter nicht zweimal eintippen, wenn sich die Kampfrichter z.B. zwischen Einzel- und Mannschaftsmeisterschaften nicht ändern.

#### Daten prüfen

![Daten prüfen: Übersicht](daten-pruefen.png)

Über diesen Menüpunkt öffnen Sie ein Fenster, das Ihnen Informationen zum aktuellen Stand der Eingabe darstellt. Sie erhalten eine Übersicht über fehlerhafte bzw. korrekte Eingaben. Dabei müssen Sie jedoch beachten, dass diese Angaben auf Erfahrungswerten basieren und in vielen Fällen auf Fehler in der Eingabe hinweisen. Es wird damit nicht garantiert, dass bestimmte Eingaben mit absoluter Sicherheit richtig oder falsch sind. Es ist aber i.d.R. gut, sich markierte Punkte genauer anzusehen.

![Daten prüfen: Meldung](daten-pruefen-anmeldung.png)
![Daten prüfen: Zeiten](daten-pruefen-zeiten.png)
![Daten prüfen: Zusatzwertungspunkte](daten-pruefen-hlw.png)
![Daten prüfen: Mannschaftsmitglieder](daten-pruefen-mannschaftsmitglieder.png)

Das Fenster enthält die Registerkarten "Übersicht", "Meldung", "Meldezeiten", "Zeiten", "Zusatzwertungspunkte" und "Ähnlichkeiten". Bei Einzelwettkämpfen kommen "Jahrgang" und "Namen" hinzu, bei Mannschaftswettkämpfen "Mannschaftsmitglieder" (z.B. für Mannschaften, für die noch keine Mitglieder gemeldet sind) und "Mannschaftsnamen".

### Das Menü: Durchführen

#### Laufliste (Wettkämpfe mit Runden)

Bei Regelwerken, die in Vorläufen, Halbfinals und Finals ausgetragen werden (z.B. internationale Wettkämpfe nach ILS-Regeln), erscheint im Menü "Durchführen" der Punkt "Laufliste". Die Läufe werden dort für jede Runde einzeln erstellt.

![Menü: Laufliste](laufliste-runden-menu.png)

- **Ablauf festlegen:** legt für jede Altersklasse und Disziplin fest, welche Runden geschwommen werden. Für jede Runde werden Typ (z.B. Vorlauf oder Finale), die Anzahl der Qualifikationsplätze für die nächste Runde und eine Id festgelegt. Mit "+" und "−" werden Runden hinzugefügt oder entfernt.
  - Über das Menü "Bearbeiten" können die Runden der weiblichen Altersklassen auf die männlichen übertragen und die Ids durchnummeriert werden, wahlweise weiblich ungerade und männlich gerade oder fortlaufend.
  - Im Beispiel haben die ersten beiden Disziplinen einen Vorlauf, aus dem sich 8 Teilnehmer für das Finale qualifizieren. Die Ids sind für weiblich ungerade und für männlich gerade.
- **Neu:** erstellt die Läufe einer Runde. Zur Auswahl stehen alle Disziplinen und Runden, für die bereits feststeht, wer startet, mit ihrer Id und der Anzahl der Teilnehmer. Die Finals nach einem Vorlauf erscheinen erst, wenn der Vorlauf ausgewertet ist.
- **Bearbeiten:** ändert die Läufe einer bereits erstellten Runde.
- **Löschen:** löscht die Läufe einer Runde.
- **Anzeigen:** zeigt die Läufe einer Runde an.

![Ablauf festlegen](laufliste-ablauf.png)
![Ablauf festlegen: Bearbeiten](laufliste-ablauf-menu.png)
![Neue Laufliste](laufliste-runden-neu.png)

#### Startunterlagenkontrolle

Über diesen Menüpunkt können Sie festlegen welche Teilnehmer einer Startpasskontrolle unterzogen werden sollen. Dabei steht Ihnen ein Assistent zur Verfügung, der Sie bei der Auslosung der Startunterlagenkontrolle unterstützt, so dass Sie die Auswahl nicht manuell vornehmen müssen. Diese Auswahl können Sie aber bei Bedarf jederzeit Ihren Wünschen anpassen.

![Startunterlagenkontrolle](startunterlagen.png)
![Menü](startunterlagen-menu.png)
![Assistent](startunterlagen-assistent.png)

#### Dopingkontrolle

Die Auslosung der Dopingkontrolle ist identisch zur [Startunterlagenkontrolle](#Startunterlagenkontrolle).

#### Elektronische Zeitnahme

![Elektronische Zeitnahme](elektronische-zeitnahme.png)

Die Funktion "Elektronische Zeitnahme" wurde für die "Deutschen Meisterschaften im Rettungsschwimmen" hinzugefügt und ermöglicht die Übernahme von Zeiten aus einer elektronischen Zeitmessanlage. Die Zeiten kommen über das Netzwerk von AlphaTiming oder aus einer ARES21-Ergebnisdatei (siehe [Optionen](#Optionen)). Wenn JAuswertung mit einer Zeitmessanlage verbunden ist, kann über den Knopf "Aktualisieren" das aktuelle Ergebnis abgerufen werden. Im Bereich "Lauf auswählen" kann aus den Läufen von JAuswertung ausgewählt werden. JAuswertung versucht dabei den passenden Lauf der elektronischen Zeitmessung im rechten Bereich zu ermitteln und anzuzeigen. Mit dem Knopf "Eintragen" werden die Zeiten aus der elektronischen Zeitmessung übernommen.

Die Verbindung mit einer elektronischen Zeitnahme erfolgt über das Netzwerk (AlphaTiming) oder über eine ARES21-Ergebnisdatei. Die benötigten Einstellungen stehen im Menüpunkt "Extras" → "Optionen" zur Verfügung.

**Hinweis:** Ggf. stellt die Zeitnahme mehrere Zeiten pro Bahn zur Verfügung. Aus diesen kann die gewünschte Zeit ausgewählt werden.

#### Zielrichterentscheid

Der Zielrichterentscheid ist eine Besonderheit, die mit dem DLRG-Regelwerk von 2008 aus dem DSV-Regelwerk übernommen wurde. Diese tritt dann ein, wenn in einem Lauf bei mehreren Teilnehmern der gleichen Altersklasse die manuell gestoppte Zeit dem Zieleinlauf widerspricht (bei vollautomatischer Zeitnahme tritt ein Zielrichterentscheid also nicht ein). In diesem Fall erhalten alle Teilnehmer die gleiche Zeit. Die Platzierung in dieser Disziplin wird entsprechend dem Zieleinlauf festgelegt, so dass die Teilnehmer trotz gleicher Zeit unterschiedliche Plätze einnehmen. Dies gilt jedoch nur, wenn nicht in einem anderen Lauf ein weiterer Teilnehmer der gleichen Altersklasse die gleiche Zeit geschwommen hat.

![Zielrichterentscheid](zielrichterentscheid.png)

JAuswertung geht davon aus, dass die im Falle eines Zielrichterentscheids betroffenen Teilnehmer die gleiche Zeit erhalten und entsprechend eingegeben werden. Wenn Sie also einen Zielrichterentscheid hinzufügen möchten, listet Ihnen JAuswertung die in Frage kommenden Läufe mit den entsprechenden Teilnehmern auf. Aus dieser Liste können Sie anschließend den richtigen auswählen.

**Anmerkung:** Sollte Ihr Zielrichterentscheid nicht aufgeführt werden, so liegt wahrscheinlich ein Eingabefehler vor.

In der Liste der aufgeführten ausgewählten Zielrichterentscheide werden die Teilnehmer zuerst anhand ihrer Bahnen sortiert aufgelistet. Sie können die Reihenfolge der Teilnehmer per Drag'n'Drop ändern.

![Zielrichterentscheid hinzufügen](zielrichterentscheid-add.png)
![Zielrichterentscheide korrigieren](zielrichterentscheid-korrektur.png)

#### Urkunden

![Urkundeneditor](urkundeneditor.png)

Unter "Urkunden" gibt es zwei Einträge: "Mehrkampf" bearbeitet die Urkunde für die Mehrkampfwertung, "Disziplinenwertung" die Urkunde für die Wertung einzelner Disziplinen. Beide Urkunden werden getrennt gestaltet.

Mit dem Urkundeneditor können Sie bestehende Urkunden bedrucken lassen, so dass Sie diese nicht von Hand ausfüllen müssen. Dazu können Sie einzelne Textfelder erstellen, ausrichten und deren Schriftart ändern. Über das normale Druckmenü können dann die Urkunden auch altersklassenweise gedruckt werden.

Folgende Texte in den Textfeldern werden automatisch ersetzt:

- \<Name\>
- \<Gliederung\>
- \<Altersklasse\>
- \<Geschlecht\>
- \<Punkte\>
- \<Platz\>
- \<Wertung\>
- \<Mitglieder\>
- \<Mitglieder2\>
- \<Zeiten1\>
- \<Zeiten2\>
- \<h\>
- \<hh\>
- \<m\>
- \<mm\>
- \<s\>
- \<ss\>
- \<s,0\>
- \<ss,0\>
- \<s,00\>
- \<ss,00\>

Beachten Sie bitte die \< und \> um jedes Wort. Der Satz "\<Name\> belegte in der Altersklasse \<Altersklasse\> \<Geschlecht\> den \<Platz\>. Platz" würde also z.B. auf der gedruckten Urkunde wie folgt aussehen "Musterstadt 1 belegte in der Altersklasse AK 12 weiblich den 3. Platz". Die Texte \<Mitglieder\> und \<Mitglieder2\> werden bei Mannschaftswettkämpfen durch die Mannschaftsmitglieder ersetzt. \<Mitglieder\> erstellt dabei eine kommagetrennte Liste, \<Mitglieder2\> schreibt jedes Mitglied in eine eigene Zeile. Durch \<Wertung\> wird bei der Disziplinenwertung der Name der Disziplin eingesetzt; bei der Mehrkampfwertung wird hier "Mehrkampf" eingetragen. \<Zeiten1\> setzt die Zeiten als kommagetrennte Liste ein, \<Zeiten2\> jede Zeit in eine eigene Zeile. Die übrigen Platzhalter liefern Teile der geschwommenen Zeit: \<h\>, \<m\> und \<s\> die Stunden, Minuten und Sekunden, die doppelten Buchstaben dieselben Werte zweistellig, ",0" bzw. ",00" hängt Zehntel bzw. Hundertstel an (z.B. \<ss,00\>). Diese Zeitangaben werden nur gefüllt, wenn genau eine Disziplin geschwommen wird oder die Urkunde für die Disziplinenwertung gedruckt wird.

#### Ausgabefilter

Über diesen Menüpunkt gelangen Sie in die Verwaltung der Ausgabefilter. Ausgabefilter ermöglichen es mehrere Wettkämpfe in einem zu verwalten und trotzdem getrennte Ergebnisse, Protokolle und Meldelisten drucken und exportieren zu können. Auf der linken Seite des Fensters sehen Sie die zurzeit eingerichteten Filter. Hier können Sie einzelne Filter hinzufügen bzw. entfernen. Beachten Sie, dass der Standardfilter weder entfernt noch geändert werden kann. Er enthält immer alle Teilnehmer bzw. Mannschaften. Auf der rechten Seite sehen Sie den zurzeit ausgewählten Ausgabefilter. Hier können Sie den Namen des Filters ändern, wobei leere Namen nicht erlaubt sind. Unter dem Namen finden Sie eine Liste der Gliederungen, die zu diesem Filter gehören. Mit den beiden darunterliegenden Knöpfen können Sie weitere Gliederungen zu diesem Filter hinzufügen bzw. entfernen.

![Ausgabefilter](ausgabefilter.png)

### Das Menü: Information

#### Strafenkatalog

Der Strafenkatalog enthält eine Liste aller Strafen des Regelwerks, die in Kapitel und Paragraphen unterteilt sind. Werden während eines Wettkampfs Strafen vergeben und ein eigener Text eingetragen, werden diese "neuen" Strafen im Kapitel "Sonstiges" aufgeführt. Dies ist sinnvoll, da im Regelwerk z.B. Strafen für fehlerhafte Wechsel vorgesehen sind. Während eines Wettkampfs ist aber auch der Vermerk "beim Wechsel vom 3. auf den 4. Schwimmer" sinnvoll. Wurde dies bei einer Strafe einmal eingetragen, kann diese beim nächsten Auftreten direkt ausgewählt werden.

![Strafenkatalog](strafenkatalog.png)

Zur Unterstützung ist jeder Strafe ein Symbol zugeordnet:

- Grüner Haken: Keine Strafe (0 Strafpunkte)
- Blitz in gelbem Kreis: Strafpunkte
- Roter Kreis mit weißem X: Disqualifikation
- Fußspuren: Nicht angetreten
- Haus: Ausschluss

**Anmerkung:** Die Regelwerke für Mannschaftswettkämpfe enthalten erweiterte Fehlercodes. Dabei wird neben der Strafe auch die Nummer des Verursachers bzw. des Wechsels angegeben. Z.B. kann für falsches Schleppen einer Puppe P2-3 gewählt werden, so dass direkt ablesbar ist, dass der dritte Schwimmer die Strafe P2 verursacht hat. Diese Erweiterung ist jedoch im Regelwerk so nicht vorgesehen.

#### Strafenliste

Die Strafenliste zeigt alle vergebenen Strafen des aktuellen Wettkampfs nach Läufen sortiert an. Hier haben Sie die Möglichkeit, diese noch einmal auf Richtigkeit zu überprüfen und ggf. zu korrigieren.

![Strafenliste](strafenliste.png)

#### Statistiken

![Statistiken: Übersicht](statistiken.png)
![Statistiken: Gliederungsdetails](statistiken-gliederungsdetails.png)

Unter diesem Menüpunkt können einige Auswertungen rund um den Wettkampf angezeigt werden.

#### Laufpräsentation

Die Laufpräsentation dient zur Darstellung der Informationen über den aktuellen sowie den nächsten Lauf z.B. über einen Videobeamer. Die Anzeige wechselt zeitgesteuert zwischen der aktuellen Laufnummer und dem nächsten Lauf.

Ein Klick mit der linken Maustaste wechselt zum nächsten Lauf, ein Klick mit einer anderen Maustaste zum vorherigen.

Folgende Tasten können zum Wechsel zum nächsten Lauf genutzt werden: Pfeil rechts, Pfeil unten, Leertaste, Enter, Bild ab

Folgende Tasten können zum Wechsel zum vorherigen Lauf genutzt werden: Pfeil links, Pfeil oben, Backspace, Bild auf

Weitere Tasten:

- "F11" oder "F": Vollbild ein- bzw. ausschalten; "1" bzw. "2": Vollbild auf dem ersten bzw. zweiten Bildschirm
- "M": Anzeige spiegeln
- "I": Farben umkehren (schwarze Schrift auf weißem Grund)
- "S": sofort zwischen Laufnummer und nächstem Lauf wechseln
- "Esc": Vollbild bzw. Laufpräsentation beenden

#### Wettkampf herunterladen

Diese Funktion lädt den Wettkampf von einer anderen laufenden Instanz von JAuswertung herunter. Dies ist nur in Kombination mit der Laufpräsentation sinnvoll, um die Anzeige mit der aktuellen Eingabe abzugleichen.

### Das Menü: Extras

Das Menü "Extras" enthält den Menüpunkt "Optionen".

![Menü: Extras](menu-extras.png)

#### Optionen

![Optionen: Allgemein](optionen-allgemein.png)

Über den Menüpunkt "Optionen" können Sie ein Fenster öffnen, in dem sich weitere Einstellungen vornehmen lassen. Das Fenster enthält die Registerkarten "Allgemein", "Druckschrift", "Drucken", "Sicherung", "Entwickler-Optionen", "Anzeige", "Elektronische Zeitnahme", "Werbung", "Http-Server" und "CSV".

Über "Allgemein" legen Sie mit "Einzelwettkampf beim Start öffnen" fest, ob beim Start ein Einzel- oder ein Mannschaftswettkampf nach aktuellem Regelwerk erstellt wird. Die zweite Einstellungsmöglichkeit betrifft das Drucken von Strafpunkten, wenn Sie diese Option aktivieren, wird automatisch bei jeder vergebenen Strafe ein Strafenlaufzettel mit allen nötigen Daten gedruckt. Dies ist vor allem bei Freundschaftswettkämpfen sinnvoll, wenn der Protokollführer mehrere Funktionen im Kampfgericht erfüllt. Die beiden letzten Optionen schalten die Warnungen bei der Eingabe von sehr hohen bzw. sehr niedrigen Zeiten ein. Da im Normalfall nur Zeiten geschwommen werden, die nicht höher sind als 5 * Rec-Wert der aktuellen Disziplin, handelt es sich bei auffälligen Zeiten meistens um Tippfehler. Diese können so vermieden werden.

![Anzeige](optionen-anzeige.png)

Im Bereich "Anzeige" kann die geteilte Ansicht gewählt werden. Dabei wird das Fenster in einen oberen und einen unteren Bereich unterteilt. Der obere enthält die Eingabefunktionen und der untere die Punkte Ergebnisse und Drucken. Dies ist jedoch nur bei hohen Auflösungen sinnvoll. Daher wird bei niedrigen Auflösungen die geteilte Oberfläche nicht automatisch gewählt. Für diese Einstellung muss JAuswertung neu gestartet werden. Der zweite Punkt "Text in der Lauf- und Zusatzwertungsliste linksbündig" beeinflusst die Ausrichtung von Texten in diesen Listen. Mit dem dritten Punkt kann JAuswertung mitgeteilt werden, dass nach Möglichkeit redundante Informationen vermieden werden, um Platz auf den Ausdrucken zu sparen.

![Sicherung](optionen-sicherung.png)

Über den Bereich "Sicherung" können Sie eine automatische Sicherung anlegen lassen. Dazu geben Sie ein Verzeichnis und den Abstand in Minuten an (standardmäßig 30). Die Sicherungen werden dort unter dem Namen "backup-" mit Datum und Uhrzeit und der Endung ".wk" gespeichert. Diese unterscheidet sich von der Funktion "Datei" → "Automatische Sicherungskopie speichern" dadurch, dass den Dateinamen die aktuelle Uhrzeit hinzugefügt wird. Dadurch existieren Backups mit denen die einzelnen Änderungen im Wettkampf nachvollzogen werden können.

![CSV](optionen-csv.png)

Über die Registerkarte "CSV" können Einstellungen zum CSV-Export und -Import vorgenommen werden. Diese beziehen sich auf die Trennzeichen, die beim CSV-Export/-Import berücksichtigt werden. In normalen CSV-Dateien werden "," als Trennzeichen benutzt. Microsoft Excel nutzt aber die aktuellen Spracheinstellungen zum Export und Import. Dadurch werden Zahlen mit "," getrennt z.B. "123,4" und das Trennzeichen ";" genutzt. Je nachdem mit welchen Programmen Sie arbeiten, müssen Sie diese Option entsprechend wählen.

**Anmerkung:** Standardmäßig ist die zu Excel kompatible Variante gewählt.

![Elektronische Zeitnahme](optionen-elektronische-zeitnahme.png)

Auf der Registerkarte "Elektronische Zeitnahme" wählen Sie, woher JAuswertung die Zeiten einer elektronischen Zeitmessanlage liest:

- **AlphaServer / AlphaTiming:** Die Läufe kommen über das Netzwerk von [AlphaTiming](../alphatiming/alphatiming.html). Als Server geben Sie den Rechner an, auf dem AlphaTiming läuft.
- **ARES21-Ergebnisdatei:** Die Läufe werden aus einer Ergebnisdatei der Zeitmessanlage "Ares 21" von "OMEGA" gelesen. Als Datei geben Sie den Pfad zu dieser Datei an.

![Werbung](optionen-werbung.png)

JAuswertung unterstützt das Einblenden von Werbebannern unter- bzw. oberhalb verschiedener Ausdrucke. Diese Einstellung wirkt sich nur auf Ausdrucke aus, die im Allgemeinen vor einem Wettkampf verschickt bzw. während eines Wettkampfs ausgehängt werden. Ergebnisse können so z.B. mit den Logos von Sponsoren versehen werden. Für Hoch- und Querformat können Sie je ein Bild für oben und unten wählen; mit "Werbung eingeschaltet" wird die Werbung insgesamt ein- oder ausgeschaltet.

![Http-Server](optionen-http-server.png)

Über die Registerkarte "Http-Server" können Sie den integrierten HTTP-Server von JAuswertung einstellen.
Normalerweise sollten Sie den Standardport nutzen ("Standardport"). Unter Linux kann es notwendig sein, den Port auf einen Wert über 1024 zu ändern, da die unteren Ports für Benutzer gesperrt sind. Beachten Sie aber, dass sich damit der Aufruf in Ihrem Browser ändert. Der HTTP-Server kann normalerweise von Ihrem Rechner aus über die URL "http://localhost/index.html" angesprochen werden. Wenn Sie den Port auf z.B. 8080 ändern, sieht die URL wie folgt aus: "http://localhost:8080/index.html". Den Port für den HTTP-Server können Sie nur ändern, wenn der HTTP-Server nicht gestartet ist.

Unter "Filterung festlegen" wählen Sie, welche Daten der HTTP-Server bereitstellt: "Alle Daten bereitstellen", "Nur vollständige Disziplinen bereitstellen" oder "Nur freigegebene Daten bereitstellen". Bei der letzten Einstellung legen Sie über den Knopf "Freigegebene Daten" in der [oberen Knopfleiste](#Die_obere_Knopfleiste) fest, welche Daten freigegeben sind.

**Hinweis:** Der eigentliche Start des HTTP-Servers erfolgt über den Knopf mit dem Server-Symbol in der oberen Knopfleiste. Mit dem HTTP-Server können Sie, wenn Sie mehrere Rechner vernetzen, direkt auf die Daten von JAuswertung zugreifen, ohne den Auswerter stören zu müssen. Beachten Sie aber, dass jede Anfrage Rechenzeit benötigt und den Rechner des Auswerters damit zusätzlich belastet. Dies gilt vor allem für den Download von PDF-Dateien. Sie sollten den HTTP-Server nur intern nutzen, da er nicht darauf ausgelegt ist, große Mengen an Daten/Anfragen zu bewältigen.

![Druckschrift](optionen-druckschrift.png)

Über die Registerkarte "Druckschrift" können Sie die Schriftart für Ausdrucke auswählen. Standardmäßig wird die Schriftart "DLRG Univers 55 Roman" gewählt, sofern sie vorhanden ist.

![Drucken](optionen-drucken.png)

Über die Registerkarte "Drucken" können Sie die Orientierung der Ergebnisse im Protokoll einstellen. Standardmäßig werden die Ergebnisse um 90 Grad gedreht gedruckt. Wird also das Protokoll im Hochformat gedruckt, erscheinen die Ergebnisse im Querformat. Bei dieser Einstellung werden die Ergebnisse in den meisten Fällen am besten gedruckt. Wenn Sie die Ergebnisse im Hochformat erhalten wollen, so müssen Sie die Option "Ergebnisse waagrecht im Protokoll drucken" aktivieren.

Sie können festlegen, ob beim Druck von Lauflisten leere Bahnen mitgedruckt werden ("Leere Bahnen drucken"). Zusätzlich können Sie festlegen, ob beim Druck von Startkarten auch für in einem Lauf nicht genutzte Bahnen Startkarten gedruckt werden sollen.

Bei der Disziplinenwertung ist es Geschmackssache, ob die Punkte mitgedruckt werden sollen oder nicht ("Punkte in der Disziplinenwertung drucken"). Zur einfacheren Unterscheidung von Ergebnissen unterstützt JAuswertung Checksummen, mit denen festgestellt werden kann, ob zwei Ergebnisse unterschiedlich sind. Diese Checksummen können auf jedes Ergebnis gedruckt werden ("Checksumme in Ergebnissen drucken"). Sind die Checksummen unterschiedlich, so sind auch die Ergebnisse unterschiedlich. Wenn die Checksummen gleich sind, ist die Wahrscheinlichkeit sehr hoch, dass die Ergebnisse gleich sind. In seltenen Fällen kann es jedoch vorkommen, dass zwei Ergebnisse mit gleichen Checksummen unterschiedlich sind. Mit der Option „"Nicht angetreten" in der Strafenliste drucken“ kann festgelegt werden, ob in Ausdrucken der Strafenliste auch "nicht angetretene" Teilnehmer berücksichtigt werden. "Platzierungen in Ergebnissen drucken" ermöglicht es zu wählen, ob die Platzierungen in den einzelnen Disziplinen bei der Mehrkampfwertung mitgedruckt werden. Mit "Gliederungsnamen bei Mannschaften nicht drucken" erscheint bei Mannschaften nur der Mannschaftsname, z.B. wenn dieser die Gliederung bereits enthält.

Mit der Option "Namen der Mannschaftsmitglieder in der Zusatzwertung-Liste drucken" besteht die Möglichkeit zu wählen, ob die Namen der ersten vier Mannschaftsmitglieder in die Zusatzwertung-Liste gedruckt werden sollen.

Die Stärke von Grautönen ist stark vom eingesetzten Drucker und den Einstellungen im Treiber abhängig. Daher kann die Intensität des Grautons für die Zeilenmarkierung in Tabellen manuell festgelegt werden. Dies geschieht über den Regler unter "Helligkeit der hervorgehobenen Zeilen".

![Entwickler-Optionen](optionen-entwickler-optionen.png)

Die Registerkarte "Entwickler-Optionen" ist für Tests und die Fehlersuche gedacht. Im Wettkampfbetrieb sollten alle Punkte ausgeschaltet bleiben. Änderungen werden erst nach einem Neustart vollständig wirksam.

- **Funktionen in Entwicklung:** schaltet noch nicht freigegebene Funktionen frei, z.B. nicht freigegebene Wertungen, den DSM-Modus für Lauflisten, einen Knopf zum Wechseln der Altersklassen und Testläufe über die Zeitnahme-Adresse "dummy".
- **Diagnose für Entwickler:** zusätzliche Protokollierung, z.B. Zugriffe auf die Oberfläche außerhalb des dafür vorgesehenen Threads, ausführliche Meldungen des Plugin-Managers, System-Informationen im Info-Dialog und ein häufigeres Hochladen der Ergebnisse.

### Das Menü: ?

![Menü: ?](menu-info.png)

Dieses Menü bietet Informationen zu JAuswertung. Der Punkt "Hilfe" führt zu dieser Anleitung, der Punkt "Tipps" zeigt ausgewählte Hilfen an und der Punkt "Info", stellt einige Informationen zu JAuswertung dar.

![Tipps des Tages](tipps.png)
![Über JAuswertung](about.png)

## Die obere Knopfleiste

![Obere Knopfleiste](knopfleiste.png)

Diese Knopfleiste stellt Funktionen zur Verfügung, die weitestgehend über Menüs zu erreichen sind. Die Funktionen entsprechen von links nach rechts den folgenden Menüpunkten:

- ["Datei" → "Neu"](#Neu.2C_.C3.96ffnen.2C_Speichern.2C_Speichern_unter.E2.80.A6)
- ["Datei" → "Öffnen"](#Neu.2C_.C3.96ffnen.2C_Speichern.2C_Speichern_unter.E2.80.A6)
- ["Datei" → "Speichern"](#Neu.2C_.C3.96ffnen.2C_Speichern.2C_Speichern_unter.E2.80.A6)
- ["Bearbeiten" → "Rückgängig"](#R.C3.BCckg.C3.A4ngig_und_Wiederherstellen)
- ["Bearbeiten" → "Wiederherstellen"](#R.C3.BCckg.C3.A4ngig_und_Wiederherstellen)
- ["Vorbereiten" → "Laufliste" → "Bearbeiten/Anzeigen"](#Laufliste)
- ["Vorbereiten" → "Daten prüfen"](#Daten_pr.C3.BCfen)
- HTTP-Server starten
- Freigegebene Daten auswählen (nur aktiv, wenn der HTTP-Server läuft und nur freigegebene Daten bereitstellt)
- Live-Upload starten (Zugangsdaten unter ["Datei" → "Eigenschaften"](#Eigenschaften))
- Ausgabefilter auswählen
- Informationen über den aktuellen Stand der Eingabe

Der Knopf zur Bearbeitung der Laufliste nimmt dabei eine Sonderstellung ein. Ist die Sperrung der Laufliste aktiviert, so wird der Knopf nicht deaktiviert sondern auf die Funktion "Anzeigen" umgeschaltet.

Mit dem Knopf mit dem Server-Symbol können Sie den HTTP-Server aktivieren bzw. wieder deaktivieren. Mit dem HTTP-Server können Sie, wenn Sie mehrere Rechner vernetzen, direkt auf die Daten von JAuswertung zugreifen, ohne den Auswerter stören zu müssen. Beachten Sie aber, dass jede Anfrage Rechenzeit benötigt und den Rechner des Auswerters damit zusätzlich belastet. Dies gilt vor allem für den Download von PDF-Dateien. Sie sollten den HTTP-Server nur intern nutzen, da er nicht darauf ausgelegt ist, große Mengen an Daten/Anfragen zu bewältigen. Beachten Sie bitte, dass der Aufruf der Seiten von der Einstellung des Ports abhängt (siehe ["Extras" → "Optionen"](#Optionen)).

Mit dem Knopf "Freigegebene Daten" legen Sie fest, welche Disziplinen bereits freigegeben sind und über den HTTP-Server veröffentlicht werden dürfen. Der Knopf ist nur aktiv, solange der HTTP-Server läuft und auf "Nur freigegebene Daten bereitstellen" eingestellt ist. Solange noch nicht alle Eingaben freigegeben sind, weist der Knopf darauf hin. Mit "Drucken" → "Ergebnisse" → "Ergebnisse (Detaillierte Freigabe)" können die Ergebnisse mit einer eigenen Auswahl der freigegebenen Daten gedruckt werden.

Der Knopf ganz rechts zeigt den Stand der Eingabe: Für jede Altersklasse und jedes Geschlecht steht dort, bis zu welcher Disziplin alle Zeiten eingegeben sind.

![Stand der Eingabe](knopfleiste-eingabestand.png)

Links neben dem Stand der Eingabe ist die Auswahl von "Ausgabefiltern" möglich. Diese beeinflussen nicht die Eingabe und Auswertung eines Wettkampfs, können aber die Ausgabe einschränken. So ist es möglich die Meisterschaften z.B. mehrerer Bezirke in einem Wettkampf durchzuführen und getrennte Ergebnisse zu erstellen. Die Ausgabefilter beziehen sich nur auf die Ausgabe von Ergebnissen, Protokollen und Meldelisten beim Drucken und beim Export. Ist das Auswahlfeld deaktiviert, sind keine Ausgabefilter definiert. Sie können über den Menüpunkt ["Durchführen" → "Ausgabefilter"](#Ausgabefilter) Ausgabefilter einrichten und ändern. Funktionen für Ausgaben z.B. Ausdrucke signalisieren, dass sie von einem Ausgabefilter beeinflusst werden durch ein Icon "Auge".

## Linke Knopfleisten

Über die linken Knopfleisten können Sie durch die einzelnen Hauptfunktionen von JAuswertung blättern. Je nach ausgewähltem Knopf wird die entsprechende Funktion aktiviert. Beachten Sie, dass einige Funktionen nicht immer aktiviert sind. Wenn die gesamte Funktionalität hinter einem Knopf deaktiviert ist, erscheint eine kurze Information darüber, wann diese Funktionalität genutzt werden kann.

![JAuswertung - Schwimmereingabe](panel-anmeldung.png)

### Meldung

Durch einen Klick auf "Meldung" wird die Eingabe von Teilnehmern oder Mannschaften aktiviert. Je nach aktuellem Wettkampf unterscheidet sich das Aussehen des Fensters, da bei einem Mannschaftswettkampf kein Vor- und Nachname existiert. Gelbe Felder müssen ausgefüllt werden, weiße Felder können freigelassen werden. Wird keine Startnummer eingetragen, so wird automatisch die nächste freie Startnummer für den Teilnehmer gewählt.

Bei Mannschaftswettkämpfen können Sie auch mehrere Mannschaften einer Gliederung auf einmal hinzufügen. Geben Sie dazu wie gewohnt die Daten in den oberen Feldern ein. Zusätzlich schreiben Sie dann in das Feld Anzahl die gewünschte Menge an Mannschaften und klicken auf den Hinzufügen-Knopf darunter. Die eingefügten Mannschaften werden automatisch durchnummeriert. Wenn Sie also als Name "Musterort" gewählt haben, werden die Mannschaften "Musterort 1", "Musterort 2", ... genannt. Beachten Sie dabei aber, dass die Mannschaften bis auf den Namen identisch sind. Sie sind also alle in der gleichen Altersklasse und nehmen mit den gleichen Meldezeiten an den gleichen Disziplinen teil.

![Eingabe bei Mannschaftswettkämpfen](panel-anmeldung-mannschaft.png)

**Hinweis**: Wenn Sie neue Teilnehmer oder Mannschaften zu einem Wettkampf hinzufügen, nachdem Sie eine Laufliste erstellt haben, werden diese nicht automatisch in die Laufliste einsortiert. Sie können diese aber über den Lauflisteneditor manuell einsortieren, oder eine neue Laufliste erstellen.

### Meldungen

Hier wird die aktuelle Meldeliste dargestellt. Über die Felder im linken Teil kann die Auswahl der dargestellten Teilnehmer bzw. Mannschaften eingeschränkt werden. Dabei sind die Textfelder Filter, das heißt gibt man z.B. nur den Buchstaben g ein, werden alle Teilnehmer bzw. Mannschaften angezeigt, die den Buchstaben g im Namen tragen. Sind alle Felder leer, werden alle Teilnehmer bzw. Mannschaften dargestellt. Durch einen Rechtsklick auf einen Teilnehmer bzw. eine Mannschaft wird ein Kontextmenü geöffnet, das das Bearbeiten und Löschen erlaubt, es können hier aber auch Strafen vergeben werden.

![Meldungen mit Kontextmenü](panel-meldungen.png)
![Meldungen: Laufanzeige](panel-meldungen-laufanzeigen.png)
![Meldungen: Teilnehmer/Mannschaft bearbeiten](schwimmer-bearbeiten.png)

Die Fenster zur Bearbeitung von Teilnehmern und Mannschaften unterscheiden sich nur geringfügig und sind im Wesentlichen selbsterklärend.

Bei Mannschaften enthält der Reiter "Meldung" zusätzlich die Mannschaftsmitglieder mit Name, Geschlecht und Jahrgang sowie, je nach Regelwerk, mehrere Meldepunkte (z.B. A und B).

![Mannschaft bearbeiten: Meldung](mannschaft-bearbeiten-meldung.png)

Das Kontextmenü enthält die folgenden Punkte:

- "Laufanzeige": zeigt die Läufe, in denen der Teilnehmer bzw. die Mannschaft startet
- "Bearbeiten", "Starter bearbeiten" und "Löschen"
- "Vor- und Nachname vertauschen"
- "Strafe vergeben": öffnet den Strafeneditor des Teilnehmers
- "Umbenennen" → "Gliederung" bzw. "Qualifikationsgliederung": benennt die Gliederung für alle ihre Teilnehmer bzw. Mannschaften um

### Zeiteneingabe

Hier können Sie Zeiten einzelner Teilnehmer eingeben. Dazu können Sie im Bereich "Auswahl" angeben, welche Disziplin eingetragen werden soll und wie viele Teilnehmer gleichzeitig angezeigt werden können. Über den Knopf "weiter" werden alle Felder wieder freigegeben. Dieser Knopf verändert keine Daten, er schafft lediglich Platz für neue Eingaben. Im Bereich "Status" werden ggf. Eingabefehler angezeigt, dies soll nur zu Ihrer Orientierung dienen.

![Zeiteneingabe mit fehlerhaften Angaben](panel-zeiteneingabe.png)

Im Bereich "Zeiteneingabe" findet die eigentliche Eingabe statt. Sie können in einem der Felder unter "Startnummer" die Startnummer eines Teilnehmers eingeben. Genauere Angaben zu dem Teilnehmer erscheinen dann direkt neben diesem Feld und das Feld unter "Zeiteneingabe" wird aktiviert und Sie können direkt eine Zeit eintragen. Beachten Sie, dass die Eingabe der Zeit direkt durchgeführt wird. Wenn Sie also eine Zeit von 1:23,4 eingeben, wird der entsprechende Teilnehmer kurzzeitig eine Zeit von 0:00,1 dann von 0:01,2 dann von 0:12,3 und anschließend die richtige Zeit haben.

Es stehen zur einfacheren Eingabe folgende Tastaturkürzel in den Feldern zur Zeiteneingabe zur Verfügung:

- "c" öffnet den Dialog, um eine Strafe nach Fehlercode zu vergeben. Diese Strafe wird zu bestehenden Strafen hinzugefügt.
- "d" fügt dem Teilnehmer/der Mannschaft eine "Disqualifikation" hinzu
- "n" setzt den Teilnehmer/die Mannschaft auf "Nicht angetreten" (allerdings nur wenn keine Zeit eingegeben wurde)
- "p" öffnet ein Fenster zur Eingabe von Strafpunkten. Diese werden zu bestehenden Strafpunkten addiert.
- "#" entfernt eingegebene Strafen
- "m" oder "+" öffnet ein Fenster, in dem aus mehreren gestoppten Zeiten die Mittelzeit bestimmt wird
- "w" fügt die Strafe "Zurückziehen" hinzu
- "f" oder "b" setzt den Teilnehmer/die Mannschaft auf "Aufgegeben" (nur wenn keine Zeit eingegeben wurde)

Mit den Pfeiltasten oben und unten wechseln Sie zwischen den Zeilen, mit "Strg + Pfeil links" in das Feld für die Startnummer und mit "Strg + Pfeil rechts" auf den Knopf für die Strafe.

Die Fenster zu "c" und "p" tragen beide den Titel "Strafpunkteeingabe": Bei "c" wählen Sie eine Strafe über ihren Code aus dem Strafenkatalog, bei "p" geben Sie nur Strafpunkte ein.

![Strafe nach Code aus dem Strafenkatalog (Taste "c")](strafencode.png)
![Strafeneditor](strafeneditor.png)
![Strafeneditor mit nicht gewählter Disziplin (z.B. in der AK Offen)](strafeneditor-disziplin-nicht-gewaehlt.png)
![Strafenassistent: Code](strafenwizard-code.png)
![Strafenassistent: Details](strafenwizard-details.png)
![Nur Strafpunkte eingeben (Taste "p")](strafpunkte.png)

### Laufzeiten

![Laufzeiten](panel-laufzeiten.png)

Die Funktionen der "Laufzeiten" stehen nur zur Verfügung wenn auch die Laufliste mit JAuswertung verwaltet wird, ermöglicht aber die höchstmögliche Eingabegeschwindigkeit. Über den Punkt "Lauf" im Bereich "Übersicht" können Sie direkt den Lauf auswählen, den Sie eingeben möchten. Im Rest des Bereichs "Übersicht" werden nähere Informationen zu dem entsprechenden Lauf dargestellt. Im Bereich "Lauf" werden die einzelnen Teilnehmer in der Reihenfolge ihrer Bahnen aufgelistet und Sie können direkt die Zeiten in dieser Reihenfolge eingeben. Die Eingabe der Zeit wird direkt durchgeführt und das Ergebnis aktualisiert.

Es stehen zur einfacheren Eingabe folgende Tastaturkürzel in den Feldern zur Zeiteneingabe zur Verfügung:

- "c" öffnet den Dialog, um eine Strafe nach Fehlercode zu vergeben. Diese Strafe wird zu bestehenden Strafen hinzugefügt.
- "d" fügt dem Teilnehmer/der Mannschaft eine "Disqualifikation" hinzu
- "n" setzt den Teilnehmer/die Mannschaft auf "Nicht angetreten" (allerdings nur wenn keine Zeit eingegeben wurde)
- "p" öffnet ein Fenster zur Eingabe von Strafpunkten. Diese werden zu bestehenden Strafpunkten addiert.
- "#" entfernt eingegebene Strafen
- "m" oder "+" öffnet ein Fenster, in dem aus mehreren gestoppten Zeiten die Mittelzeit bestimmt wird
- "w" fügt die Strafe "Zurückziehen" hinzu
- "f" oder "b" setzt den Teilnehmer/die Mannschaft auf "Aufgegeben" (nur wenn keine Zeit eingegeben wurde)
- "z" oder "," zeigen den Zieleinlauf des aktuellen Laufs an

Der Knopf "Zielrichterentscheid" ermöglicht den Zugriff auf eine Funktion, die durch das DLRG-Regelwerk von 2008 eingeführt wurde. Die Beschreibung dazu finden Sie unter ["Durchführen" → "Zielrichterentscheid"](#Zielrichterentscheid)

**Hinweis 1:** Mit den Pfeiltasten oben und unten wechseln Sie zwischen den Bahnen; in der ersten bzw. letzten Bahn wechseln Sie zum vorherigen bzw. nächsten Lauf. "Bild ab" bzw. "Strg + Enter" oder "Strg + Pfeil unten" wechseln direkt zum nächsten Lauf, "Bild auf" bzw. "Strg + Pfeil oben" zum vorherigen.

**Hinweis 2:** Mit der Taste \<Enter\> können Sie die Eingabe einer Zeit beenden und zur nächsten Bahn wechseln. Wenn Sie die letzte Zeit eingegeben haben, wird automatisch der Zieleinlauf angezeigt.

### Zusatzwertung

Die Eingabe der Zusatzwertungspunkte funktioniert nach dem gleichen System wie die Eingabe der Zeiten mit der "Zeiteneingabe". Als Besonderheit ist jedoch anzumerken, dass obwohl ein Teilnehmer bzw. eine Mannschaft gefunden wurde, das Feld "Zusatzwertungspunkte" deaktiviert bleiben kann. Ist dies der Fall ist der Teilnehmer in einer Altersklasse, in der keine Zusatzwertung durchgeführt wird. Dieses Problem wird ebenfalls im Bereich "Status" angezeigt.

Bei der Eingabe von Mannschaften können die Punkte für jeden Schwimmer einzeln eingegeben werden. Dazu wird an die Startnummer ein Buchstabe angehängt: "a" für den ersten Schwimmer, "b" für den zweiten usw. Der entsprechende Buchstabe wird automatisch auf die Zusatzwertung-Startkarten gedruckt. An der Zusatzwertung nehmen so viele Schwimmer teil, wie die Altersklasse mindestens Mannschaftsmitglieder verlangt; die übrigen Schwimmer nehmen nicht an der Zusatzwertung teil.

Zur schnelleren Eingabe setzt "F3" den Teilnehmer auf "n" (nicht angetreten), "F4" trägt 0 Punkte und "F5" 200 Punkte ein. Mit "+" bzw. "-" wechseln Sie in die nächste bzw. vorherige Zeile.

![Eingabe von Zusatzwertungspunkten](panel-hlw-eingabe.png)

**Hinweis:** Bei der Eingabe der Zusatzwertungspunkte markieren "n" und "n.a." einen Schwimmer als "Nicht angetreten", "d" als disqualifiziert.

### Mitglieder

Dieser Bereich ist nur bei Mannschaftswettkämpfen vorhanden. In ihm können mit JTeams ausgedruckte Mannschaftsmeldebögen zur Meldung von Mannschaftsmitgliedern eingescannt werden. Der dort abgebildete QR-Code enthält alle Informationen, um die eingegebenen Mannschaftsmitglieder der richtigen Mannschaft zuzuordnen.

**Hinweis:** Geeignet sind 2D-Code-Scanner, die eine Tastatur simulieren; nicht alle Geräte können das. Achten Sie deshalb darauf, dass der Fokus auf das Eingabefeld gesetzt ist, wenn Sie einen QR-Code scannen.

**Hinweis:** Es gibt neben 2D-Code-Scannern auch die Möglichkeit mittels App und Smartphone den Code einzuscannen und per Netzwerk zu übertragen. Dafür muss auf dem genutzten Rechner eine passende Zusatzsoftware des jeweiligen Anbieters installiert werden.

![Mitglieder](panel-mannschaftsmitglieder.png)

### Ergebnisse

Die aktuellen Ergebnisse werden im unteren Bereich des Fensters dargestellt. Wenn Sie mehr Platz für andere Teile von JAuswertung benötigen, können Sie unter "Extras" → "Optionen" → "Anzeige" die "Geteilte Oberfläche" ausschalten, wodurch die Ergebnisse über einen zusätzlichen Knopf in der linken Knopfleiste erreichbar sind und nicht mehr dauerhaft den unteren Fensterbereich belegen.

![Ergebnisse mit Kontextmenü](panel-ergebnisse.png)

Durch die Knöpfe im oberen Bereich kann die gewünschte Altersklasse sowie das Geschlecht ausgewählt werden. Die Ansicht der Ergebnisse kann auch zur Bearbeitung einzelner Teilnehmer bzw. Mannschaften genutzt werden. Über einen Rechtsklick öffnet sich ein Kontextmenü mit den Punkten "Laufanzeige", "Bearbeiten", "Löschen", "Strafe vergeben" und "Zurückziehen". Zusätzlich können bestimmte Funktionen per Doppelklick durchgeführt werden. Diese hängen von der Spalte ab, in die geklickt wurde:

- Platz, Name, Gliederung, Jahrgang, Punkte, Diff: Öffnet das Fenster zum Bearbeiten eines Teilnehmers bzw. einer Mannschaft.
- Zeit, Punkte (Je Disziplin): Öffnet ein Fenster zur Eingabe der Zeit für diese Disziplin (nicht bei Wettkämpfen mit Runden).
- Strafe (Je Disziplin): Öffnet den Strafeneditor für diese Disziplin.
- Zusatzwertung: Öffnet ein Fenster zur Eingabe der Zusatzwertungspunkte.

**Hinweis:** Bei der Eingabe der Zusatzwertungspunkte markieren "n" und "n.a." einen Schwimmer als "Nicht angetreten", "d" als disqualifiziert.

### Drucken

Hier können die Daten in verschiedenen Varianten gedruckt werden. Die Knöpfe sind nur dann aktiviert, wenn die entsprechenden Daten gedruckt werden können. Zu jeder Druckfunktion existiert eine Vorschau. Über diese kann auch das Seitenlayout eingestellt werden. Diese Einstellungen werden gespeichert und sind beim nächsten Start von JAuswertung wieder verfügbar.

Um die Druckfunktionen übersichtlicher zu gestalten wurden diese gruppiert. Die Gruppen haben die Überschrift "Wettkampf", "Protokoll", "Ergebnisse", "Laufliste" und "Vordrucke". Jede einzelne Gruppe können Sie durch einen Klick auf die Titelzeile ein- bzw. ausblenden, so dass Sie nur die Funktionen sehen, die Sie zurzeit benötigen. Beim Start von JAuswertung ist nur die Gruppe "Wettkampf" ausgeklappt.

**Tipp:** Mit "F11" drucken Sie direkt die Ergebnisse der zuletzt vollständig eingegebenen Altersklasse, mit "F12" die Ergebnisse aller Altersklassen. Mit "Strg + F11" bzw. "Strg + F12" öffnet sich vorher ein Fenster, in dem Sie die Auswahl anpassen können.

![Drucken](panel-drucken.png)

- Wettkampf:
  - Meldungen: Ausdruck einer kompakten Liste der Meldungen
  - Meldezeiten: Ausdruck aller Meldungen mit Meldezeiten
  - Namentliche Meldung der Mannschaftsmitglieder: Meldebogen mit den Mannschaftsmitgliedern einer Gliederung (nur bei Mannschaftswettkämpfen)
  - Startunterlagenkontrolle: Ausdruck der zur Kontrolle ausgelosten Teilnehmer bzw. Mannschaften
  - Dopingkontrolle: Ausdruck der zur Kontrolle ausgelosten Teilnehmer bzw. Mannschaften
  - Regelwerkseinstellungen: Detaillierter Ausdruck aller Einstellungen des Regelwerkseditors
  - Disziplinen: Kompakte Liste aller Disziplinen nach Altersklassen
  - Statistiken: Statistiken zum Wettkampf wie Teilnehmerzahlen und teilnehmende Gliederungen sowie gliederungsspezifische Statistiken
  - Strafenkatalog: Liste aller Strafen des Strafenkatalogs

![Drucken: Wettkampf](panel-drucken-wettkampf.png)

- Protokoll:
  - Protokoll: Vollständiges Protokoll des Wettkampfs gemäß Regelwerk
  - Veranstaltungsinformationen: Ausdruck der Informationen aus "Datei" → "Eigenschaften"
  - Kampfrichter: Liste der Kampfrichter
  - Informationsseite: Ausdruck der Informationsseite aus "Datei" → "Eigenschaften"
  - Zielrichterentscheide: Liste der Zielrichterentscheide

![Drucken: Protokoll](panel-drucken-protokoll.png)

- Ergebnisse:
  - Ergebnisse: Liste der Ergebnisse
  - Ergebnisse (Detaillierte Freigabe): Ergebnisse mit einer eigenen Auswahl der freigegebenen Disziplinen
  - Disziplinenwertung: Ergebnisse der Disziplinenwertung
  - Gesamtwertung: Gesamtwertung des Wettkampfs
  - Siegerliste: Liste der ersten drei Plätze für jede Altersklasse
  - Siegerliste je Disziplin: Liste der ersten drei Plätze für jede Disziplin.
  - Medaillenspiegel: Ausdruck eines Medaillenspiegels
  - Laufzeiten: Tabellarischer Ausdruck der Zeiten nach Läufen
  - Strafenliste: Liste der vergebenen Strafen
  - Urkunden: Ausgefüllte Urkunden
  - Urkunden der Disziplinenwertung: Ausgefüllte Urkunden für die Disziplinenwertung
  - Weitermeldung: Ausdruck eines Meldebogens mit den Ergebnissen des Wettkampfs
  - Zusatzwertungsergebnisse: Ausdruck der Ergebnisse der Zusatzwertung
  - Schnellste Zeiten: Schnellste Zeiten je Disziplin und Altersklasse
  - Gebrochene Rec-Werte: Liste der gebrochenen Rec-Werte
  - Grenzwerte: Liste der erreichten bzw. verletzten [Grenzwerte](#Grenzwerte)

![Drucken: Ergebnisse](panel-drucken-ergebnisse.png)

- Laufliste:
  - Laufliste: Tabellarische Laufliste
  - Meldeergebnis: Liste der Meldungen mit dem Ergebnis der Laufeinteilung
  - Sprecherlaufliste: Detaillierte Laufliste für Veranstaltungssprecher
  - Kampfrichter-Laufliste: Kompakte und übersichtliche Laufliste für Kampfrichter (Wenn die Schriftart nicht zu breit ist, werden zwei Läufe in einer Zeile ausgedruckt)
  - Recorder-Laufliste: Laufliste für die Protokollführung an der Zeitnahme
  - Laufübersicht: Kurze Übersicht über den Verlauf des Wettkampfs
  - Laufeinteilung: Liste der Teilnehmer bzw. Mannschaften mit den jeweiligen Starts
  - Kompakte Laufeinteilung: Kompakte Version der Laufeinteilung (ob diese gedruckt werden kann, hängt von der Laufliste ab)
  - Bahnenliste (Liste der Teilnehmer je Bahn): Liste der Starts je Bahn für Zeitnehmer
  - Ausgefüllte Startkarten: Ausgefüllte Startkarten (Weitere Informationen zum Umgang mit dem Ausdruck finden sich im Dokument "Startkartendruck")
  - Ausgefüllte Zieleinlaufkarten: Zieleinlaufkarten mit ausgefülltem Lauf und Disziplin (Weitere Informationen zum Umgang mit dem Ausdruck finden sich im Dokument "Startkartendruck")

![Drucken: Laufliste](panel-drucken-laufliste.png)

- Vordrucke:
  - Startkarten: Leere Startkarten
  - Zieleinlaufkarten: Leere Zieleinlaufkarten
  - Fehlermeldekarten: Leere Fehlermeldekarten

![Drucken: Vordrucke](panel-drucken-vordrucke.png)

Einige Druckfunktionen werden durch die Ausgabefilter beeinflusst. Genaueres dazu erfahren Sie unter [Ausgabefilter](#Ausgabefilter). Wird eine Druckfunktion gerade durch einen Ausgabefilter beeinflusst, wird dies durch ein Symbol mit einem Auge dargestellt.

**Tipp 1:** Zur Unterstützung beim Drucken von Ergebnissen und Protokollen werden unvollständige Eingaben, d.h. fehlende Zeiten bzw. Zusatzwertungspunkte, durch ein gelbes Ausrufezeichen signalisiert.

**Tipp 2:** Die Startkarten für den Schwimmwettkampf und die Zusatzwertung werden so gedruckt, dass die Startkarten einer Bahn hintereinander liegen.

**Tipp 3:** Wenn Ausgabefilter aktiv sind, werden Funktionen, die davon betroffen sind, mit einem Symbol "Auge" markiert.
