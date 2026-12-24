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

import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.lang.reflect.Constructor;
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
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.IPlugin;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.JPFrame;
import de.df.jutils.plugin.PluginManager;

/**
 * A time faster than the record needs the user's confirmation; a rejected time leaves the stored one unchanged.
 */
class JTimeEditorTest {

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

    private void enter(String eingabe, boolean antwort) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class);
                    MockedStatic<DialogUtils> dialogs = mockStatic(DialogUtils.class)) {
                dialogs.when(() -> DialogUtils.askAndWarn(any(Window.class), anyString(), anyString(), anyString()))
                        .thenReturn(antwort);
                JTimeEditor editor = new JTimeEditor(controller, zeiteingabe, schwimmer, 1);
                editor.integer.setText(eingabe);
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
    void einePlausibleZeitWirdGespeichertUndGemeldet() throws Exception {
        enter("10001", false);

        assertEquals(6001, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, quelle);
    }

    @Test
    void eineBestaetigteZeitSchnellerAlsDerRekordWirdGespeichert() throws Exception {
        enter("5900", true);

        assertEquals(5900, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, quelle);
    }

    @Test
    void eineAbgelehnteZeitLaesstDieGespeicherteZeitUnveraendert() throws Exception {
        schwimmer.setZeit(1, 7000);

        enter("5900", false);

        assertEquals(7000, schwimmer.getZeit(1));
        verifyNoEvent();
    }

    @Test
    void eineUnveraenderteZeitWirdNichtGemeldet() throws Exception {
        schwimmer.setZeit(1, 6001);

        enter("10001", false);

        verifyNoEvent();
    }
}
