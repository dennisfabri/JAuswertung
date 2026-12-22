package de.df.jauswertung.core.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitgliedermeldung;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.io.exception.FileLoadException.Reason;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;

class WettkampfSessionSperreTest {

    @TempDir
    Path verzeichnis;

    private String bisherigesTmpdir;
    private WettkampfSession session;
    private WettkampfSession zweiteInstanz;

    @BeforeEach
    void vorbereiten() throws IOException {
        bisherigesTmpdir = System.setProperty("java.io.tmpdir",
                Files.createDirectory(verzeichnis.resolve("sperren")).toString());
        session = neueSession();
        zweiteInstanz = neueSession();
    }

    @AfterEach
    void aufraeumen() {
        session.schliesse();
        zweiteInstanz.schliesse();
        System.setProperty("java.io.tmpdir", bisherigesTmpdir);
    }

    private static WettkampfSession neueSession() {
        return neueSession(Filemode.Competition);
    }

    private static WettkampfSession neueSession(Filemode mode) {
        WettkampfSession neu = new WettkampfSession(leer(), (grund, gruende) -> {
        });
        neu.setMode(mode, leer());
        return neu;
    }

    private static MannschaftWettkampf leer() {
        return new MannschaftWettkampf(new Regelwerk(1, false, FormelDLRG2007.ID), new Strafen());
    }

    private String datei(String name) {
        return verzeichnis.resolve(name).toString();
    }

    private String andereSchreibweise(String name) {
        return verzeichnis.resolve("sperren").resolve("..").resolve(name).toString();
    }

    private String gespeicherterWettkampf(String name) {
        String datei = datei(name);
        assertTrue(OutputManager.speichereWettkampf(datei, session.getWettkampf()));
        return datei;
    }

    private static FileLoadException assertLadefehler(Reason grund, WettkampfSession plugin, String datei) {
        AWettkampf<?> offen = plugin.getWettkampf();
        String name = plugin.getFilename();

        FileLoadException e = assertThrows(FileLoadException.class, () -> plugin.load(datei));

        assertEquals(grund, e.getReason());
        assertSame(offen, plugin.getWettkampf());
        assertEquals(name, plugin.getFilename());
        return e;
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "ungueltig\0.wk", "fehlt.wk" })
    void eineDateiDieEsNichtGibtWirdNichtGefunden(String datei) {
        assertLadefehler(Reason.NOT_FOUND, session, datei);
    }

    @Test
    void einFehlgeschlagenesLadenBehaeltDieOffeneDateiUndIhreSperre() {
        String offen = datei("a.wk");
        assertTrue(session.saveAs(offen));

        assertLadefehler(Reason.NOT_FOUND, session, datei("fehlt.wk"));

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, offen);
    }

    @Test
    void eineNichtAnlegbareSperrdateiHeisstNichtBereitsGeoeffnet() {
        String datei = gespeicherterWettkampf("a.wk");
        System.setProperty("java.io.tmpdir", verzeichnis.resolve("fehlt").toString());

        assertLadefehler(Reason.NOT_LOCKABLE, session, datei);
    }

    @Test
    void einWettkampfEnthaeltKeineMannschaftsmitgliedermeldung() {
        WettkampfSession teams = neueSession(Filemode.Teammembers);

        FileLoadException e = assertLadefehler(Reason.WRONG_CONTENT, teams, gespeicherterWettkampf("a.wk"));

        assertEquals(Mannschaftsmitgliedermeldung.class, e.getExpectedContent());
    }

    @Test
    void eineMannschaftsmitgliedermeldungWirdGeladen() throws FileLoadException {
        WettkampfSession teams = neueSession(Filemode.Teammembers);
        String datei = datei("a.wkmm");
        assertTrue(teams.saveAs(datei));
        teams.schliesse();
        WettkampfSession neu = neueSession(Filemode.Teammembers);
        try {
            neu.load(datei);

            assertEquals(datei, neu.getFilename());
        } finally {
            neu.schliesse();
        }
    }

    @Test
    void nachFehlgeschlagenemLadenLaesstSichDieDateiOeffnen() throws Exception {
        String datei = datei("a.wk");
        Files.writeString(Path.of(datei), "kein Wettkampf");
        assertLadefehler(Reason.UNREADABLE, session, datei);
        gespeicherterWettkampf("a.wk");

        session.load(datei);

        assertEquals(datei, session.getFilename());
    }

    @Test
    void nachFalschemInhaltLaesstSichDieDateiOeffnen() throws FileLoadException {
        String datei = datei("a.wk");
        assertTrue(OutputManager.speichereObject(datei, "kein Wettkampf"));
        assertEquals(AWettkampf.class, assertLadefehler(Reason.WRONG_CONTENT, session, datei).getExpectedContent());
        gespeicherterWettkampf("a.wk");

        session.load(datei);

        assertEquals(datei, session.getFilename());
    }

    @Test
    void nachFehlgeschlagenemSpeichernUnterGelingtDerNaechsteVersuch() throws IOException {
        String datei = datei("neu/a.wk");
        assertFalse(session.saveAs(datei));
        Files.createDirectory(verzeichnis.resolve("neu"));

        assertTrue(session.saveAs(datei));
    }

    @Test
    void speichernUnterMitFalscherEndungBehaeltDieSperreDerOffenenDatei() {
        String offen = datei("a.wk");
        assertTrue(session.saveAs(offen));

        assertThrows(IllegalArgumentException.class, () -> session.saveAs(datei("a.txt")));

        assertEquals(offen, session.getFilename());
        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, offen);
        assertThrows(IllegalArgumentException.class, () -> zweiteInstanz.saveAs(datei("a.txt")));
    }

    @Test
    void ladenDerOffenenDateiInAndererSchreibweiseAendertNichts() throws FileLoadException {
        String datei = gespeicherterWettkampf("a.wk");
        session.load(datei);
        AWettkampf<?> offen = session.getWettkampf();

        session.load(andereSchreibweise("a.wk"));

        assertSame(offen, session.getWettkampf());
        assertEquals(datei, session.getFilename());
    }

    @Test
    void speichernUnterDerOffenenDateiInAndererSchreibweiseSpeichertSie() throws IOException {
        String datei = datei("a.wk");
        assertTrue(session.saveAs(datei));
        Files.delete(Path.of(datei));

        assertTrue(session.saveAs(andereSchreibweise("a.wk")));

        assertTrue(Files.exists(Path.of(datei)));
        assertEquals(datei, session.getFilename());
    }

    @Test
    void eineKopieDarfDieOffeneDateiErsetzenOhneDieSperreAbzugeben() {
        String datei = datei("a.wk");
        assertTrue(session.saveAs(datei));

        assertTrue(session.saveCopyAs(datei, session.getWettkampf()));
        assertTrue(session.saveCopyAs(andereSchreibweise("a.wk"), session.getWettkampf()));

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, datei);
    }

    @Test
    void eineZweiteInstanzBekommtDieOffeneDateiInKeinerSchreibweise() {
        assertTrue(session.saveAs(datei("a.wk")));

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, andereSchreibweise("a.wk"));
        assertFalse(zweiteInstanz.saveAs(andereSchreibweise("a.wk")));
        assertFalse(zweiteInstanz.saveCopyAs(andereSchreibweise("a.wk"), zweiteInstanz.getWettkampf()));
    }

    @Test
    void nachDemWechselDerDateiIstDieVorherigeFrei() throws FileLoadException {
        String vorher = datei("a.wk");
        assertTrue(session.saveAs(vorher));
        assertTrue(session.saveAs(datei("b.wk")));

        zweiteInstanz.load(vorher);

        assertEquals(vorher, zweiteInstanz.getFilename());
    }
}
