# FAQ

## Was bedeuten die Symbole in Eingabefeldern?

Ein Warnsymbol zeigt an, dass das Feld ausgefüllt werden muss. Ein Fehlersymbol zeigt an, dass das Feld fehlerhafte Angaben enthält.

## JAuswertung wird während der Ausführung langsamer und belegt mehr Speicher. Woran liegt das?

JAuswertung richtet einige Funktionen erst dann ein, wenn sie zum ersten Mal benötigt werden. Dies reduziert zum einen die Zeit, die zum Starten benötigt wird, und zum anderen auch den Speicherbedarf während des Betriebs. Jedes Mal, wenn Sie eine Funktion aufrufen, die Sie bisher nicht benötigt haben, wird diese eingerichtet und belegt ab diesem Zeitpunkt zusätzlichen Arbeitsspeicher. Langsamer wird die Anwendung normalerweise nur, wenn der zur Verfügung stehende Arbeitsspeicher ausgeschöpft ist.

## Ich habe einen Fehler gefunden, wo kann ich diesen melden?

Fehler im Programm können Sie an [bugs@dennisfabri.de](mailto:bugs@dennisfabri.de) schicken.

## Wie kann ich die Warnung bei hohen Zeiten abschalten?

Über den Menüpunkt "Extras" → "Optionen" können Sie auf der Registerkarte "Allgemein" die Warnung abschalten.

## Welche Tastaturkürzel stehen bei der Eingabe zur Verfügung?

Bei der Zeiten- und Laufzeiteneingabe können direkt Strafen vergeben werden: "n" setzt, solange keine Zeit eingetragen wurde, "Nicht angetreten", "d" setzt immer "Disqualifiziert", "p" öffnet ein Fenster zur Strafpunkteeingabe und "#" löscht immer eine Strafe. Alle Kürzel finden Sie unter [Bedienung](../programme/bedienung.html).

Bei der Zeiten-, Laufzeiten- und Zusatzwertung-Eingabe können Sie zwischen den einzelnen Zeilen durch Drücken der Pfeiltasten oben und unten wechseln.
Bei der Laufzeiteneingabe können Sie mit den Pfeiltasten oben und unten zwischen den einzelnen Bahnen wechseln, sind Sie in der ersten oder letzten belegten Bahn angekommen, können Sie durch erneutes Drücken der jeweiligen Pfeiltaste zum nächsten Lauf wechseln.

## Beim Seriendruck mit Microsoft Word werden die Punkte teilweise mit sehr vielen Nachkommastellen angegeben. Ist das ein Fehler?

Jein, es ist ein Fehler in Microsoft Word, der mit der Darstellung von Dezimalzahlen in Computern zusammenhängt.

Umgehung des Fehlers: Exportieren Sie die Ergebnisse von JAuswertung in eine CSV-Datei. Diese kann mit Microsoft Word ebenfalls als Datenquelle genutzt werden. Da hier die Punkte als Text gespeichert werden, hat Microsoft Word keine Probleme mit der Darstellung, da diese bereits von JAuswertung korrekt vorgenommen wurde.

**Erklärung:** Microsoft Word ignoriert beim Seriendruck sämtliche Formatierungen, die in Excel vorgenommen wurden und stellt die Zahlen so dar, wie sie gespeichert wurden. Leider können nicht alle Dezimalzahlen exakt gespeichert werden, so dass die nächstmögliche Zahl gespeichert wird. Z.B.:

- 1320,64: 1320,6400000000001
- 1257,31: 1257,3099999999999

Die Zahlen unterscheiden sich um ca. 0,0000000000001 vom richtigen Wert, was normalerweise völlig ausreichend ist. Bei der Anzeige sieht es allerdings nicht so gut aus.

## JAuswertung kann einige Excel-Dateien nicht öffnen. Mit Excel ist das problemlos möglich.

JAuswertung nutzt ein freies Programm, um Excel-Dateien zu lesen. Daher kann es zu Problemen mit einigen Elementen kommen. Zu diesen gehören

- Bilder,
- Diagramme,
- Formulare und
- einige Formeln und Makros.

Sollten Sie Probleme haben, speichern Sie die Datei einfach als CSV-Datei. Dieses Format bereitet weniger Probleme.

## Beim PDF-Export zeigt mir die Statusanzeige immer eine Seite mehr an, als anschließend im PDF-Dokument enthalten sind.

Die Seiten werden nacheinander geschrieben. Dabei wird jeweils geprüft, ob auf eine Seite etwas ausgegeben werden muss. Während dieser Überprüfung wird eine Seite mehr angegeben, als anschließend im Dokument erscheinen.

Diese Anzeige bleibt so lange bestehen, bis alle Daten geschrieben wurden. Es ist also nicht die Überprüfung, die an dieser Stelle die meiste Zeit beansprucht.

## Anstatt der normalen Funktion hat sich ein Fenster mit dem Titel "Bug-Report" geöffnet. Was hat das zu bedeuten?

Sie sind leider auf einen Fehler in JAuswertung gestoßen. Das Fenster ermöglicht es Ihnen, die internen Fehlermeldungen zu speichern. Wenn Sie mir diese Datei per E-Mail an [bugs@dennisfabri.de](mailto:bugs@dennisfabri.de) schicken, erleichtert mir das, den Fehler zu beseitigen.

## Überträgt der "Bug-Report" automatisch private Daten ins Internet?

Der "Bug-Report" überträgt gar keine Dateien ins Internet. Es werden ausschließlich Informationen gesammelt, die Sie in eine Datei speichern können.

## Enthält die Datei, die im "Bug-Report" gespeichert wurde, private Daten?

Der Bug-Report speichert eine Datei, in der der aktuelle Wettkampf und Informationen des Systems enthalten sind: Prozessor und Arbeitsspeicher, alle Java-Systemeigenschaften (darunter Ihr Benutzername und Ihr Benutzerverzeichnis), die installierten Schriftarten und die Namen der Drucker. Im Feld "Informationen des Benutzers zum Problem" können Sie beschreiben, was Sie gerade getan haben. Über den Knopf "Daten entfernen" können Sie die Wettkampfdaten aus dem Bug-Report entfernen. Im Editor "Daten des Bug-Reports" können Sie die automatisch erfassten Daten ändern. Beachten Sie aber bitte, dass mir alle zusätzlichen Informationen helfen können, den Fehler zu beseitigen. Darüber hinaus werden die Daten an Dritte **nicht weitergeleitet** und nach der Beseitigung des Fehlers **gelöscht**.
