package de.df.jauswertung.gui.plugins;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILENAME_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTER_SELECTION;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_NEW_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InOrder;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class SessionPluginAdapterTest {

    @TempDir
    Path directory;

    private String previousTmpdir;
    private IPluginManager controller;
    private SessionPlugin core;

    @BeforeEach
    void setUp() throws IOException {
        previousTmpdir = System.setProperty("java.io.tmpdir",
                Files.createDirectory(directory.resolve("locks")).toString());
        String userDir = System.setProperty("user.dir",
                Path.of("..", "jauswertung-files", "src", "main", "resources").toAbsolutePath().toString());
        try {
            core = new SessionPlugin();
        } finally {
            System.setProperty("user.dir", userDir);
        }
        controller = mock(IPluginManager.class);
        core.setController(controller, "uid");
    }

    @AfterEach
    void tearDown() {
        core.shutDown();
        System.setProperty("java.io.tmpdir", previousTmpdir);
    }

    private static EinzelWettkampf emptyWettkampf() {
        return new EinzelWettkampf(new Regelwerk(1, true, FormelDLRG2007.ID), new Strafen());
    }

    private String file(String name) {
        return directory.resolve(name).toString();
    }

    @Test
    void ladenZeigtDenDateinamenUndSendetDasEreignis() throws FileLoadException {
        String file = file("a.wk");
        assertTrue(OutputManager.speichereWettkampf(file, emptyWettkampf()));

        core.load(file);

        InOrder order = inOrder(controller);
        order.verify(controller).setTitle("a.wk");
        order.verify(controller).sendDataUpdateEvent("Load",
                REASON_LOAD_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED,
                null, null, core);
    }

    @Test
    void speichernUnterZeigtDenDateinamenUndGiltAlsUnveraendert() {
        assertTrue(core.saveAs(file("a.wk")));

        InOrder order = inOrder(controller);
        order.verify(controller).setTitle("a.wk");
        order.verify(controller).sendDataUpdateEvent("SaveAs", REASON_FILENAME_CHANGED, null, null, core);
        order.verify(controller).setChanged(false);
    }

    @Test
    void speichernGiltAlsUnveraendert() {
        assertTrue(core.saveAs(file("a.wk")));

        assertTrue(core.save());

        verify(controller, times(2)).setChanged(false);
    }

    @Test
    void fehlgeschlagenesSpeichernUnterAendertNichts() {
        assertFalse(core.saveAs(file("fehlt/a.wk")));

        verify(controller, never()).setTitle(any());
        verify(controller, never()).setChanged(false);
    }

    @Test
    void einNeuerWettkampfLeertDenTitelUndSendetDasEreignis() {
        core.setWettkampf(emptyWettkampf(), true);

        InOrder order = inOrder(controller);
        order.verify(controller).setTitle("");
        order.verify(controller).sendDataUpdateEvent("NewCompetition",
                REASON_NEW_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED,
                null, null, core);
    }

    @Test
    void einErsetzterWettkampfBehaeltDenTitel() {
        core.setWettkampf(emptyWettkampf(), false, "Import");

        verify(controller, never()).setTitle(any());
        verify(controller).sendDataUpdateEvent("Import",
                REASON_LOAD_WK | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED, null, null, core);
    }

    @Test
    void dasEreignisNeuerWettkampfVergisstDenDateinamen() {
        assertTrue(core.saveAs(file("a.wk")));
        clearInvocations(controller);

        core.dataUpdated(new UpdateEvent("NewCompetition", REASON_NEW_WK, core));

        assertNull(core.getFilename());
        InOrder order = inOrder(controller);
        order.verify(controller).setTitle("");
        order.verify(controller).setChanged(false);
        verify(controller, never()).setChanged(true);
    }

    @Test
    void eineAenderungGiltAlsUngespeichert() {
        core.dataUpdated(new UpdateEvent("Time", REASON_POINTS_CHANGED, core));

        verify(controller).setChanged(true);
        verify(controller, never()).setChanged(false);
    }

    @Test
    void einNeuerDateinameGiltAlsGespeichert() {
        core.dataUpdated(new UpdateEvent("SaveAs", REASON_FILENAME_CHANGED, core));

        InOrder order = inOrder(controller);
        order.verify(controller).setChanged(true);
        order.verify(controller).setChanged(false);
    }

    @Test
    void dieZeiteingabeSendetSchwimmerUndDisziplinMitDemEingebendenPanelAlsQuelle() {
        EinzelWettkampf wk = emptyWettkampf();
        Teilnehmer schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        IFeature panel = mock(IFeature.class);

        core.createZeiteingabeService(panel).setZeit(schwimmer, 0, 6000);

        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 0, panel);
    }
}
