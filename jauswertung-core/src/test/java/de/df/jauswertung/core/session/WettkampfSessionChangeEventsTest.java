package de.df.jauswertung.core.session;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILENAME_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTER_SELECTION;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_NEW_WK;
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

class WettkampfSessionChangeEventsTest {

    private static final long LOADED = REASON_LOAD_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION
            | REASON_FILTERS_CHANGED;

    record Event(String reason, long reasonBits) {
    }

    @TempDir
    Path directory;

    private String previousTmpdir;
    private final List<Event> events = new ArrayList<>();
    private WettkampfSession session;

    @BeforeEach
    void setUp() throws IOException {
        previousTmpdir = System.setProperty("java.io.tmpdir",
                Files.createDirectory(directory.resolve("locks")).toString());
        session = new WettkampfSession(emptyWettkampf(),
                (reason, reasonBits, _, _) -> events.add(new Event(reason, reasonBits)));
    }

    @AfterEach
    void tearDown() {
        session.close();
        System.setProperty("java.io.tmpdir", previousTmpdir);
    }

    private static MannschaftWettkampf emptyWettkampf() {
        return new MannschaftWettkampf(new Regelwerk(1, false, FormelDLRG2007.ID), new Strafen());
    }

    private String savedWettkampf(String name) {
        String file = directory.resolve(name).toString();
        assertTrue(OutputManager.speichereWettkampf(file, emptyWettkampf()));
        return file;
    }

    @Test
    void ladenMeldetDenGeladenenWettkampf() throws FileLoadException {
        session.load(savedWettkampf("a.wk"));

        assertEquals(List.of(new Event("Load", LOADED)), events);
    }

    @Test
    void ladenDerOffenenDateiMeldetNichts() throws FileLoadException {
        String file = savedWettkampf("a.wk");
        session.load(file);
        events.clear();

        assertFalse(session.load(file));

        assertEquals(List.of(), events);
    }

    @Test
    void fehlgeschlagenesLadenMeldetNichts() {
        assertThrows(FileLoadException.class, () -> session.load(directory.resolve("fehlt.wk").toString()));

        assertEquals(List.of(), events);
    }

    @Test
    void einNeuerWettkampfMeldetNeuUndDateiname() {
        session.setWettkampf(emptyWettkampf(), true, "NewCompetition");

        assertEquals(List.of(new Event("NewCompetition",
                REASON_NEW_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED)),
                events);
    }

    @Test
    void einErsetzterWettkampfMeldetGeladenOhneDateiname() {
        session.setWettkampf(emptyWettkampf(), false, "Import");

        assertEquals(List.of(new Event("Import", REASON_LOAD_WK | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED)),
                events);
    }

    @Test
    void derselbeWettkampfMeldetNichts() {
        assertFalse(session.setWettkampf(session.getWettkampf(), true, "NewCompetition"));

        assertEquals(List.of(), events);
    }

    @Test
    void speichernUnterEinerNeuenDateiMeldetDenDateinamen() {
        assertTrue(session.saveAs(directory.resolve("a.wk").toString()));

        assertEquals(List.of(new Event("SaveAs", REASON_FILENAME_CHANGED)), events);
    }

    @Test
    void speichernUnterDerOffenenDateiMeldetNichts() {
        String file = directory.resolve("a.wk").toString();
        assertTrue(session.saveAs(file));
        events.clear();

        assertTrue(session.saveAs(file));

        assertEquals(List.of(), events);
    }

    @Test
    void fehlgeschlagenesSpeichernUnterMeldetNichts() {
        assertFalse(session.saveAs(directory.resolve("fehlt").resolve("a.wk").toString()));

        assertEquals(List.of(), events);
    }
}
