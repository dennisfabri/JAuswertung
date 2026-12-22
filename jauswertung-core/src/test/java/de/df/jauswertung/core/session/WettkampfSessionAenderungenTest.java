package de.df.jauswertung.core.session;

import static de.df.jauswertung.gui.UpdateEventConstants.REASON_FILENAME_CHANGED;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_FILTER_SELECTION;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_NEW_WK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;

class WettkampfSessionAenderungenTest {

    private static final long GELADEN = REASON_LOAD_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION
            | REASON_FILTERS_CHANGED;

    record Meldung(String grund, long gruende) {
    }

    @TempDir
    Path verzeichnis;

    private String bisherigesTmpdir;
    private final List<Meldung> meldungen = new ArrayList<>();
    private WettkampfSession session;

    @BeforeEach
    void vorbereiten() throws IOException {
        bisherigesTmpdir = System.setProperty("java.io.tmpdir",
                Files.createDirectory(verzeichnis.resolve("sperren")).toString());
        session = new WettkampfSession(leer(), (grund, gruende) -> meldungen.add(new Meldung(grund, gruende)));
    }

    @AfterEach
    void aufraeumen() {
        session.schliesse();
        System.setProperty("java.io.tmpdir", bisherigesTmpdir);
    }

    private static MannschaftWettkampf leer() {
        return new MannschaftWettkampf(new Regelwerk(1, false, FormelDLRG2007.ID), new Strafen());
    }

    private String gespeicherterWettkampf(String name) {
        String datei = verzeichnis.resolve(name).toString();
        assertTrue(OutputManager.speichereWettkampf(datei, leer()));
        return datei;
    }

    @Test
    void ladenMeldetDenGeladenenWettkampf() throws FileLoadException {
        session.load(gespeicherterWettkampf("a.wk"));

        assertEquals(List.of(new Meldung("Load", GELADEN)), meldungen);
    }

    @Test
    void ladenDerOffenenDateiMeldetNichts() throws FileLoadException {
        String datei = gespeicherterWettkampf("a.wk");
        session.load(datei);
        meldungen.clear();

        assertFalse(session.load(datei));

        assertEquals(List.of(), meldungen);
    }

    @Test
    void fehlgeschlagenesLadenMeldetNichts() {
        assertThrows(FileLoadException.class, () -> session.load(verzeichnis.resolve("fehlt.wk").toString()));

        assertEquals(List.of(), meldungen);
    }

    @Test
    void einNeuerWettkampfMeldetNeuUndDateiname() {
        session.setWettkampf(leer(), true, "NewCompetition");

        assertEquals(List.of(new Meldung("NewCompetition",
                REASON_NEW_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED)),
                meldungen);
    }

    @Test
    void einErsetzterWettkampfMeldetGeladenOhneDateiname() {
        session.setWettkampf(leer(), false, "Import");

        assertEquals(List.of(new Meldung("Import", REASON_LOAD_WK | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED)),
                meldungen);
    }

    @Test
    void derselbeWettkampfMeldetNichts() {
        assertFalse(session.setWettkampf(session.getWettkampf(), true, "NewCompetition"));

        assertEquals(List.of(), meldungen);
    }

    @Test
    void speichernUnterEinerNeuenDateiMeldetDenDateinamen() {
        assertTrue(session.saveAs(verzeichnis.resolve("a.wk").toString()));

        assertEquals(List.of(new Meldung("SaveAs", REASON_FILENAME_CHANGED)), meldungen);
    }

    @Test
    void speichernUnterDerOffenenDateiMeldetNichts() {
        String datei = verzeichnis.resolve("a.wk").toString();
        assertTrue(session.saveAs(datei));
        meldungen.clear();

        assertTrue(session.saveAs(datei));

        assertEquals(List.of(), meldungen);
    }

    @Test
    void fehlgeschlagenesSpeichernUnterMeldetNichts() {
        assertFalse(session.saveAs(verzeichnis.resolve("fehlt").resolve("a.wk").toString()));

        assertEquals(List.of(), meldungen);
    }
}
