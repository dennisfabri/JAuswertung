# AlphaTiming

AlphaTiming liest die Daten einer Omega-Zeitnahme (Quantum oder ARES21) über TCP oder eine serielle Schnittstelle bzw. die
Ergebnisse aus einer LENEX-Datei, speichert sie
in einer Projektdatei (`.timing`) und zeigt den laufenden Lauf an. Es wird mit JAuswertung installiert:

- **AlphaTiming** im Startmenü: die grafische Oberfläche.
- `alphatiming-tui` im Installationsverzeichnis: dieselben Funktionen als Text-Oberfläche für die Konsole.
- `alphatiming-cli` im Installationsverzeichnis: zeichnet in eine vorhandene Projektdatei auf, bis eine Taste gedrückt
  wird (`alphatiming-cli <Projektdatei>`).

## Einstellungen & Aufnahme

![AlphaTiming](alphatiming.png)

- **Zeitmessung:** "Omega" für eine Quantum- oder ARES21-Anlage oder "LENEX" für Ergebnisdateien im LENEX-Format.
- **Quelle:** Art der Verbindung. Über "TCP" werden Host und Port der Zeitmessanlage angegeben, bei "Serielle
  Schnittstelle" die Schnittstelle und das "Protokoll" (Quantum: 9600 Baud, 8N1; ARES21: 9600 Baud, 7E1). Mit
  "Dateiwiedergabe" wird eine früher aufgezeichnete Datei erneut abgespielt, z.B. zum Testen. Bei "LENEX" ist die Quelle
  "Datei": Gewählt wird eine LENEX-Datei, die regelmäßig erneut gelesen wird ("Prüfen alle" 1, 5, 15, 30 oder 60 Sekunden,
  Standard 5 Sekunden).
- **Aufnahme starten:** beginnt die Aufzeichnung. Sie ist erst möglich, wenn alle Pflichtfelder ausgefüllt sind; fehlende
  Angaben sind mit einem Warnsymbol markiert.
- **Wettkampfschlüssel:** kennzeichnet den Wettkampf, zu dem die Läufe gehören.
- **Zeitversatz der Zeitmessung:** gleicht eine abweichende Uhrzeit der Anlage aus (zwischen -23 und 23 Stunden).
- **Automatisch speichern:** Abstand in Sekunden (5 bis 3600), in dem die Projektdatei gesichert wird. Wurde AlphaTiming
  unerwartet beendet, bietet es beim nächsten Start an, die ungespeicherten Daten wiederherzustellen.
- **Server:** Der Knopf "Server: an/aus" stellt die aufgezeichneten Läufe für JAuswertung bereit; der "Server-Port"
  (Standard 1999) kann nur bei ausgeschaltetem Server geändert werden.
- **Empfangene Nachrichten:** zeigt die Daten, die von der Zeitmessanlage ankommen.
- **Statusleiste:** Eine Anzeige zeigt die Verbindung: grau nicht verbunden, dunkelgrün verbunden, aber seit 5 Sekunden
  kein Lebenszeichen, hellgrün Lebenszeichen oder Nachricht in den letzten 5 Sekunden; bei jeder Nachricht blinkt sie kurz.

## Live-Ansicht

![Live-Ansicht](alphatiming-live.png)

- Oben steht der aktuelle Lauf mit Wettkampf- und Laufnummer, Start- und Endzeit und der laufenden Zeit.
- Je Bahn werden die Zeit und die Platzierung angezeigt; die ersten drei Plätze sind farbig markiert.
- Darunter steht zum Vergleich der vorherige Lauf.
- Die Tabelle rechts listet alle aufgezeichneten Läufe mit Start, Ende, Dauer und Laufbezeichnung (Wettkampf-Lauf).

## Die Menüs

![Menü: Datei](alphatiming-menu-datei.png)
![Menü: Aufnahme](alphatiming-menu-aufnahme.png)

- **Datei:** Neu, Öffnen, Speichern und Speichern unter für Projektdateien sowie Beenden.
- **Aufnahme:** Aufnahme starten und beenden.

## Zeiten in JAuswertung übernehmen

- In JAuswertung unter "Extras" → "Optionen" → "Elektronische Zeitnahme" die Quelle *AlphaServer / AlphaTiming* wählen.
- Als Server den Rechner eintragen, auf dem AlphaTiming läuft. Verwendet AlphaTiming nicht den Port 1999, wird er
  angehängt, z. B. `192.168.1.20:2000`.
- Die Läufe werden dann unter "Durchführen" → "Elektronische Zeitnahme" übernommen.
