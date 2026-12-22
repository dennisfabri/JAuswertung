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

class WettkampfSessionLockTest {

    @TempDir
    Path directory;

    private String previousTmpdir;
    private WettkampfSession session;
    private WettkampfSession secondInstance;

    @BeforeEach
    void setUp() throws IOException {
        previousTmpdir = System.setProperty("java.io.tmpdir",
                Files.createDirectory(directory.resolve("locks")).toString());
        session = newSession();
        secondInstance = newSession();
    }

    @AfterEach
    void tearDown() {
        session.close();
        secondInstance.close();
        System.setProperty("java.io.tmpdir", previousTmpdir);
    }

    private static WettkampfSession newSession() {
        return newSession(Filemode.Competition);
    }

    private static WettkampfSession newSession(Filemode mode) {
        WettkampfSession created = new WettkampfSession(emptyWettkampf(), (reason, reasonBits) -> {
        });
        created.setMode(mode, emptyWettkampf());
        return created;
    }

    private static MannschaftWettkampf emptyWettkampf() {
        return new MannschaftWettkampf(new Regelwerk(1, false, FormelDLRG2007.ID), new Strafen());
    }

    private String file(String name) {
        return directory.resolve(name).toString();
    }

    private String otherSpelling(String name) {
        return directory.resolve("locks").resolve("..").resolve(name).toString();
    }

    private String savedWettkampf(String name) {
        String file = file(name);
        assertTrue(OutputManager.speichereWettkampf(file, session.getWettkampf()));
        return file;
    }

    private static FileLoadException assertLoadFails(Reason reason, WettkampfSession target, String file) {
        AWettkampf<?> open = target.getWettkampf();
        String name = target.getFilename();

        FileLoadException e = assertThrows(FileLoadException.class, () -> target.load(file));

        assertEquals(reason, e.getReason());
        assertSame(open, target.getWettkampf());
        assertEquals(name, target.getFilename());
        return e;
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "ungueltig\0.wk", "fehlt.wk" })
    void eineDateiDieEsNichtGibtWirdNichtGefunden(String file) {
        assertLoadFails(Reason.NOT_FOUND, session, file);
    }

    @Test
    void einFehlgeschlagenesLadenBehaeltDieOffeneDateiUndIhreSperre() {
        String open = file("a.wk");
        assertTrue(session.saveAs(open));

        assertLoadFails(Reason.NOT_FOUND, session, file("fehlt.wk"));

        assertLoadFails(Reason.ALREADY_OPEN, secondInstance, open);
    }

    @Test
    void eineNichtAnlegbareSperrdateiHeisstNichtBereitsGeoeffnet() {
        String file = savedWettkampf("a.wk");
        System.setProperty("java.io.tmpdir", directory.resolve("fehlt").toString());

        assertLoadFails(Reason.NOT_LOCKABLE, session, file);
    }

    @Test
    void einWettkampfEnthaeltKeineMannschaftsmitgliedermeldung() {
        WettkampfSession teams = newSession(Filemode.Teammembers);

        FileLoadException e = assertLoadFails(Reason.WRONG_CONTENT, teams, savedWettkampf("a.wk"));

        assertEquals(Mannschaftsmitgliedermeldung.class, e.getExpectedContent());
    }

    @Test
    void eineMannschaftsmitgliedermeldungWirdGeladen() throws FileLoadException {
        WettkampfSession teams = newSession(Filemode.Teammembers);
        String file = file("a.wkmm");
        assertTrue(teams.saveAs(file));
        teams.close();
        WettkampfSession created = newSession(Filemode.Teammembers);
        try {
            created.load(file);

            assertEquals(file, created.getFilename());
        } finally {
            created.close();
        }
    }

    @Test
    void nachFehlgeschlagenemLadenLaesstSichDieDateiOeffnen() throws Exception {
        String file = file("a.wk");
        Files.writeString(Path.of(file), "kein Wettkampf");
        assertLoadFails(Reason.UNREADABLE, session, file);
        savedWettkampf("a.wk");

        session.load(file);

        assertEquals(file, session.getFilename());
    }

    @Test
    void nachFalschemInhaltLaesstSichDieDateiOeffnen() throws FileLoadException {
        String file = file("a.wk");
        assertTrue(OutputManager.speichereObject(file, "kein Wettkampf"));
        assertEquals(AWettkampf.class, assertLoadFails(Reason.WRONG_CONTENT, session, file).getExpectedContent());
        savedWettkampf("a.wk");

        session.load(file);

        assertEquals(file, session.getFilename());
    }

    @Test
    void nachFehlgeschlagenemSpeichernUnterGelingtDerNaechsteVersuch() throws IOException {
        String file = file("created/a.wk");
        assertFalse(session.saveAs(file));
        Files.createDirectory(directory.resolve("created"));

        assertTrue(session.saveAs(file));
    }

    @Test
    void speichernUnterMitFalscherEndungBehaeltDieSperreDerOffenenDatei() {
        String open = file("a.wk");
        assertTrue(session.saveAs(open));

        assertThrows(IllegalArgumentException.class, () -> session.saveAs(file("a.txt")));

        assertEquals(open, session.getFilename());
        assertLoadFails(Reason.ALREADY_OPEN, secondInstance, open);
        assertThrows(IllegalArgumentException.class, () -> secondInstance.saveAs(file("a.txt")));
    }

    @Test
    void ladenDerOffenenDateiInAndererSchreibweiseAendertNichts() throws FileLoadException {
        String file = savedWettkampf("a.wk");
        session.load(file);
        AWettkampf<?> open = session.getWettkampf();

        session.load(otherSpelling("a.wk"));

        assertSame(open, session.getWettkampf());
        assertEquals(file, session.getFilename());
    }

    @Test
    void speichernUnterDerOffenenDateiInAndererSchreibweiseSpeichertSie() throws IOException {
        String file = file("a.wk");
        assertTrue(session.saveAs(file));
        Files.delete(Path.of(file));

        assertTrue(session.saveAs(otherSpelling("a.wk")));

        assertTrue(Files.exists(Path.of(file)));
        assertEquals(file, session.getFilename());
    }

    @Test
    void eineKopieDarfDieOffeneDateiErsetzenOhneDieSperreAbzugeben() {
        String file = file("a.wk");
        assertTrue(session.saveAs(file));

        assertTrue(session.saveCopyAs(file, session.getWettkampf()));
        assertTrue(session.saveCopyAs(otherSpelling("a.wk"), session.getWettkampf()));

        assertLoadFails(Reason.ALREADY_OPEN, secondInstance, file);
    }

    @Test
    void eineZweiteInstanzBekommtDieOffeneDateiInKeinerSchreibweise() {
        assertTrue(session.saveAs(file("a.wk")));

        assertLoadFails(Reason.ALREADY_OPEN, secondInstance, otherSpelling("a.wk"));
        assertFalse(secondInstance.saveAs(otherSpelling("a.wk")));
        assertFalse(secondInstance.saveCopyAs(otherSpelling("a.wk"), secondInstance.getWettkampf()));
    }

    @Test
    void nachDemWechselDerDateiIstDieVorherigeFrei() throws FileLoadException {
        String previous = file("a.wk");
        assertTrue(session.saveAs(previous));
        assertTrue(session.saveAs(file("b.wk")));

        secondInstance.load(previous);

        assertEquals(previous, secondInstance.getFilename());
    }
}
