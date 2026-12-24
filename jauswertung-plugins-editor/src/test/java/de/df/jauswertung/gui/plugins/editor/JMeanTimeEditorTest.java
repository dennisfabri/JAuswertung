package de.df.jauswertung.gui.plugins.editor;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jutils.functional.BooleanConsumer;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.IPlugin;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.JPFrame;
import de.df.jutils.plugin.PluginManager;

/**
 * One time is taken as it is, three give their median, a time faster
 * than the record needs the user's confirmation, and a rejected time leaves the stored one unchanged.
 */
class JMeanTimeEditorTest {

    private static final int REKORD = 6000;

    private Teilnehmer schwimmer;
    private IPluginManager controller;
    private final IFeature quelle = mock(IFeature.class);
    private ZeiteingabeService zeiteingabe;
    private JPFrame fenster;

    @BeforeEach
    void setUp() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        Disziplin[] disziplinen = { new Disziplin("A", REKORD, 50, 1), new Disziplin("B", REKORD, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        schwimmer.setDisciplineChoice(new boolean[] { true, true });
        controller = mock(IPluginManager.class);
        SwingUtilities.invokeAndWait(() -> fenster = mainWindow());
        doReturn(fenster).when(controller).getWindow();
        zeiteingabe = new ZeiteingabeService(new WettkampfSession(wk, (_, _, _, _) -> {
        }), (reason, reasonBits, data, additionalInformation) -> controller.sendDataUpdateEvent(reason, reasonBits,
                data, additionalInformation, quelle));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (fenster != null) {
            SwingUtilities.invokeAndWait(fenster::dispose);
        }
    }

    private static JPFrame mainWindow() {
        try {
            Constructor<JPFrame> constructor = JPFrame.class.getDeclaredConstructor(String.class, List.class,
                    PluginManager.class, IPlugin[].class, boolean.class);
            constructor.setAccessible(true);
            return constructor.newInstance("Test", List.of(), null, new IPlugin[0], false);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private final BooleanConsumer callback = mock(BooleanConsumer.class);

    private static List<JIntegerField> fields(Container container) {
        List<JIntegerField> result = new ArrayList<>();
        for (Component c : container.getComponents()) {
            if (c instanceof JIntegerField field) {
                result.add(field);
            } else if (c instanceof Container inner) {
                result.addAll(fields(inner));
            }
        }
        return result;
    }

    private void enter(boolean antwort, String... eingaben) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class);
                    MockedStatic<DialogUtils> dialogs = mockStatic(DialogUtils.class)) {
                dialogs.when(() -> DialogUtils.askAndWarn(any(Window.class), anyString(), anyString(), anyString()))
                        .thenReturn(antwort);
                JMeanTimeEditor editor = new JMeanTimeEditor(controller, zeiteingabe, schwimmer, 1, callback);
                List<JIntegerField> felder = fields(editor.getContentPane());
                for (int i = 0; i < eingaben.length; i++) {
                    felder.get(i).setText(eingaben[i]);
                }
                editor.doOk();
                editor.dispose();
            }
        });
    }

    private void verifyNoEvent() {
        verify(controller, never()).sendDataUpdateEvent(any(), anyLong(), any());
        verify(controller, never()).sendDataUpdateEvent(any(), anyLong(), any(), any(), any());
    }

    @Test
    void eineEinzelneZeitWirdGespeichertUndGemeldet() throws Exception {
        enter(false, "10001");

        assertEquals(6001, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, quelle);
        verify(callback).accept(true);
    }

    @Test
    void ausDreiZeitenWirdDerMedianGespeichert() throws Exception {
        enter(false, "10001", "10010", "10002");

        assertEquals(6002, schwimmer.getZeit(1));
    }

    @Test
    void eineBestaetigteZeitSchnellerAlsDerRekordWirdGespeichert() throws Exception {
        enter(true, "5900");

        assertEquals(5900, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, quelle);
        verify(callback).accept(true);
    }

    @Test
    void eineAbgelehnteZeitLaesstDieGespeicherteZeitUnveraendert() throws Exception {
        schwimmer.setZeit(1, 7000);

        enter(false, "", "5900");

        assertEquals(7000, schwimmer.getZeit(1));
        verifyNoEvent();
        verifyNoInteractions(callback);
    }

    @Test
    void eineUnveraenderteZeitWirdNichtGemeldetSchliesstAberDenEditor() throws Exception {
        schwimmer.setZeit(1, 6001);

        enter(false, "10001");

        verifyNoEvent();
        verify(callback).accept(true);
    }
}
