package de.df.jauswertung.gui.plugins.importexport;

import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.timeout;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JFrame;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InOrder;
import org.mockito.MockedStatic;

import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.io.IImporter;
import de.df.jauswertung.io.ImportManager;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.util.Feedback;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.gui.util.UIStateUtils;

@Timeout(value = 60, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class JImportWizardAblaufTest {

    private static final String FORMAT = "Testformat";
    private static final int FORTSCHRITT = 3;

    private record Lesevorgang(Feedback fortschritt, CompletableFuture<LinkedList<ASchwimmer>> ergebnis,
            Thread thread) {
    }

    @TempDir
    Path verzeichnis;

    private final BlockingQueue<Lesevorgang> lesevorgaenge = new LinkedBlockingQueue<>();
    private EinzelWettkampf wk;
    private SessionPlugin core;
    private Modellaenderung aenderung;
    private IPluginManager controller;
    private JFrame fenster;
    private JImportWizard wizard;

    @BeforeEach
    void vorbereiten() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        aenderung = mock(Modellaenderung.class);
        doReturn(aenderung).when(core).beginneModellaenderung();
        controller = mock(IPluginManager.class);

        IImporter importer = mock(IImporter.class);
        doReturn(FORMAT).when(importer).getName();
        doReturn(new String[] { ".test" }).when(importer).getSuffixes();
        doReturn(true).when(importer).isSupported(any());
        doAnswer(aufruf -> {
            Lesevorgang vorgang = new Lesevorgang(aufruf.getArgument(2), new CompletableFuture<>(),
                    Thread.currentThread());
            lesevorgaenge.add(vorgang);
            return vorgang.ergebnis().get();
        }).when(importer).registration(any(), any(), any(), any());
        ImportManager.getInstance().put(importer);

        SwingUtilities.invokeAndWait(() -> {
            fenster = new JFrame();
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class)) {
                wizard = new JImportWizard(fenster, core, controller, ImportExportMode.Normal);
            }
        });
    }

    @AfterEach
    void aufraeumen() throws Exception {
        if (wizard != null) {
            SwingUtilities.invokeAndWait(() -> {
                wizard.dispose();
                fenster.dispose();
            });
        }
    }

    @Test
    void einVerspaetetesErgebnisNachAbbruchUndNeustartWirdIgnoriert() throws Exception {
        Lesevorgang abgebrochen = starteLesen();
        SwingUtilities.invokeAndWait(wizard::cancel);
        Lesevorgang aktuell = starteLesen();

        abgebrochen.fortschritt().showFeedback("verspätet");
        abgebrochen.ergebnis().complete(teilnehmer());
        abgebrochen.thread().join();

        SwingUtilities.invokeAndWait(() -> {
            assertFalse(weiter(), "Das verspätete Ergebnis darf nicht übernommen werden");
            assertEquals("", suche(wizard, JTextArea.class).getFirst().getText());
        });

        aktuell.ergebnis().complete(teilnehmer());
        aktuell.thread().join();
        SwingUtilities.invokeAndWait(() -> assertTrue(weiter()));
    }

    @Test
    void derImportIstAlsAenderungMarkiertUndWirdDanachGemeldet() throws Exception {
        AtomicInteger beimEnde = new AtomicInteger();
        doAnswer(_ -> {
            beimEnde.set(wk.getSchwimmeranzahl());
            return null;
        }).when(aenderung).close();
        Lesevorgang vorgang = starteLesen();
        vorgang.ergebnis().complete(teilnehmer());
        vorgang.thread().join();

        SwingUtilities.invokeAndWait(() -> {
            assertTrue(weiter());
            wizard.finish();
        });

        InOrder reihenfolge = inOrder(core, aenderung, controller);
        reihenfolge.verify(core, timeout(10000)).beginneModellaenderung();
        reihenfolge.verify(aenderung, timeout(10000)).close();
        reihenfolge.verify(controller, timeout(10000)).sendDataUpdateEvent(any(), anyLong(), any(), any(), any());
        assertEquals(1, beimEnde.get());
    }

    @Test
    void einErneutesOeffnenNachAbbruchVerwendetDasGeleseneErgebnisNichtMehr() throws Exception {
        Lesevorgang vorgang = starteLesen();
        vorgang.ergebnis().complete(teilnehmer());
        vorgang.thread().join();
        SwingUtilities.invokeAndWait(wizard::cancel);
        EinzelWettkampf beobachtet = spy(wk);
        doReturn(beobachtet).when(core).getWettkampf();

        SwingUtilities.invokeAndWait(() -> wizard.start(false));

        verify(beobachtet, never()).addSchwimmer(any());
    }

    private LinkedList<ASchwimmer> teilnehmer() {
        LinkedList<ASchwimmer> liste = new LinkedList<>();
        liste.add(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, ""));
        return liste;
    }

    private Lesevorgang starteLesen() throws Exception {
        Path datei = Files.writeString(verzeichnis.resolve("a.test"), "");
        SwingUtilities.invokeAndWait(() -> {
            wizard.start(false);
            assertTrue(weiter());
            suche(wizard, JRadioButton.class).stream().filter(b -> FORMAT.equals(b.getText())).findFirst()
                    .orElseThrow().setSelected(true);
            assertTrue(weiter());
            suche(wizard, JTextField.class).getFirst().setText(datei.toString());
            wizard.getWizard().notifyUpdate();
            assertTrue(weiter());
            assertEquals(FORTSCHRITT, wizard.getWizard().getCurrentPageIndex());
        });
        Lesevorgang vorgang = lesevorgaenge.poll(10, TimeUnit.SECONDS);
        assertTrue(vorgang != null, "Es wurde nicht gelesen");
        return vorgang;
    }

    private boolean weiter() {
        int seite = wizard.getWizard().getCurrentPageIndex();
        wizard.getWizard().pageSwitch(true);
        return wizard.getWizard().getCurrentPageIndex() != seite;
    }

    private static <C extends Component> List<C> suche(Container wurzel, Class<C> typ) {
        List<C> gefunden = new ArrayList<>();
        for (Component c : wurzel.getComponents()) {
            if (typ.isInstance(c)) {
                gefunden.add(typ.cast(c));
            } else if (c instanceof Container container) {
                gefunden.addAll(suche(container, typ));
            }
        }
        return gefunden;
    }
}
