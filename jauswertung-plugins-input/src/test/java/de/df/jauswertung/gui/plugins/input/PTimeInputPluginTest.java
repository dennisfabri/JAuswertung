package de.df.jauswertung.gui.plugins.input;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jauswertung.util.ergebnis.FormelILSOutdoor;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPluginManager;

/**
 * Pins today's time entry before it moves into the service {@code core.zeiteingabe.ZeiteingabeService}: the value
 * that is stored and the event that is sent when a time is typed into a row.
 */
class PTimeInputPluginTest {

    private Teilnehmer schwimmer;
    private IPluginManager controller;
    private PTimeInputPlugin plugin;
    private List<JIntegerField> fields;
    private JComboBox<?> discipline;
    private Container panel;

    private void open(String formel) throws Exception {
        open(formel, 0, 0, 0);
    }

    private void open(String formel, int row, int disz, int storedTime) throws Exception {
        openPanel(formel, disz, storedTime);
        type(startnumber(row), String.valueOf(schwimmer.getStartnummer()));
    }

    private void openPanel(String formel, int disz, int storedTime) throws Exception {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, formel);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        schwimmer.setDisciplineChoice(new boolean[] { true, true });
        if (storedTime > 0) {
            schwimmer.setZeit(disz, storedTime);
        }

        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), anyString());
        Zeiteingaben.provide(core, wk, controller);

        onEdt(() -> {
            plugin = new PTimeInputPlugin();
            plugin.setController(controller, "test");
            panel = plugin.getPanelInfos()[0].getPanel();
            fields = new ArrayList<>();
            List<JComboBox<?>> boxes = new ArrayList<>();
            collect(panel, fields, boxes);
            discipline = boxes.getFirst();
            if (disz > 0) {
                discipline.setSelectedIndex(disz);
            }
        });
    }

    @Test
    void beiWettkaempfenOhneLaeufeIstDieZeiteingabeBedienbar() throws Exception {
        openPanel(FormelILS.ID, 0, 0);

        assertTrue(panel.isEnabled());
    }

    @Test
    void beiWettkaempfenMitLaeufenIstDieGanzeZeiteingabeGesperrt() throws Exception {
        openPanel(FormelILSFinals.ID, 0, 0);

        assertFalse(panel.isEnabled());
    }

    @Test
    void eineZeitWirdInHundertstelGespeichertUndAlsPunkteaenderungGemeldet() throws Exception {
        open(FormelILS.ID);

        type(input(0), "10000");

        assertEquals(6000, schwimmer.getZeit(0));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 0, plugin);
    }

    @Test
    void dieZeitGehoertZurGewaehltenDisziplin() throws Exception {
        open(FormelILS.ID);
        onEdt(() -> discipline.setSelectedIndex(1));

        type(input(0), "13050");

        assertEquals(0, schwimmer.getZeit(0));
        assertEquals(9050, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, plugin);
    }

    @Test
    void beiPlatzierungenWirdDieEingabeUnveraendertGespeichert() throws Exception {
        open(FormelILSOutdoor.ID);

        type(input(0), "3");

        assertEquals(3, schwimmer.getZeit(0));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 0, plugin);
    }

    @Test
    void eineUngueltigeZeitWirdNichtGespeichertUndNichtGemeldet() throws Exception {
        open(FormelILS.ID);

        type(input(0), "17064");

        assertEquals(0, schwimmer.getZeit(0));
        verify(controller).getFeature(eq("de.df.jauswertung.core"), anyString());
        verify(controller).getFeature(eq("de.df.jauswertung.editor"), anyString());
        verifyNoMoreInteractions(controller);
    }

    @Test
    void eineGeleerteEingabeLoeschtDieZeit() throws Exception {
        open(FormelILS.ID);
        type(input(0), "10000");

        type(input(0), "");

        assertEquals(0, schwimmer.getZeit(0));
        verify(controller, times(2)).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 0, plugin);
    }

    @Test
    void eineStrafeGehoertZurGewaehltenDisziplinUndNichtZurZeile() throws Exception {
        open(FormelILS.ID, 1, 0, 0);

        type(input(1), "d");

        assertEquals(List.of(Strafe.DISQUALIFIKATION), schwimmer.getStrafen(0));
        assertEquals(List.of(), schwimmer.getStrafen(1));
    }

    @Test
    void eineStrafeInEinerZeileJenseitsDerDisziplinanzahlWirdVergeben() throws Exception {
        open(FormelILS.ID, 3, 1, 0);

        type(input(3), "d");

        assertEquals(List.of(Strafe.DISQUALIFIKATION), schwimmer.getStrafen(1));
    }

    @Test
    void einBefehlsbuchstabeHinterEinerGespeichertenZeitLaesstDieZeitImFeld() throws Exception {
        open(FormelILS.ID, 0, 0, 6000);

        append(input(0), "#");

        assertEquals("10000", input(0).getText());
        assertEquals(6000, schwimmer.getZeit(0));
    }

    @Test
    void nichtAngetretenWirdHinterEinerGespeichertenZeitNichtVergeben() throws Exception {
        open(FormelILS.ID, 0, 0, 6000);

        append(input(0), "n");

        assertEquals(List.of(), schwimmer.getStrafen(0));
    }

    private boolean checkHighPoints(boolean antwort, AtomicInteger gefragt) throws Exception {
        AtomicBoolean result = new AtomicBoolean();
        onEdt(() -> {
            try (MockedStatic<DialogUtils> dialogs = mockStatic(DialogUtils.class)) {
                dialogs.when(() -> DialogUtils.askAndWarn(any(), anyString(), anyString(), anyString())).then(_ -> {
                    gefragt.incrementAndGet();
                    return antwort;
                });
                result.set(plugin.new DirectTimeInputAdapter(0).checkHighPoints());
            }
        });
        return result.get();
    }

    @Test
    void eineAbgelehnteZeitSchnellerAlsDerRekordHaeltDieEingabeAuf() throws Exception {
        open(FormelDLRG2007.ID);
        type(input(0), "5900");
        AtomicInteger gefragt = new AtomicInteger();

        assertFalse(checkHighPoints(false, gefragt));
        assertEquals(1, gefragt.get());
    }

    @Test
    void eineBestaetigteZeitSchnellerAlsDerRekordGiltAlsPlausibel() throws Exception {
        open(FormelDLRG2007.ID);
        type(input(0), "5900");

        assertTrue(checkHighPoints(true, new AtomicInteger()));
    }

    @Test
    void nachEinerZeitLangsamerAlsDerRekordWirdNichtGefragt() throws Exception {
        open(FormelDLRG2007.ID);
        type(input(0), "10001");
        AtomicInteger gefragt = new AtomicInteger();

        assertTrue(checkHighPoints(false, gefragt));
        assertEquals(0, gefragt.get());
    }

    private static void append(JIntegerField field, String text) throws Exception {
        onEdt(() -> {
            try {
                field.getDocument().insertString(field.getDocument().getLength(), text, null);
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
        });
        onEdt(() -> {
        });
        onEdt(() -> {
        });
    }

    private JIntegerField startnumber(int row) {
        return fields.get(2 * row);
    }

    private JIntegerField input(int row) {
        return fields.get(2 * row + 1);
    }

    private static void type(JIntegerField field, String text) throws Exception {
        onEdt(() -> field.setText(text));
        onEdt(() -> {
        });
        onEdt(() -> {
        });
    }

    private static void collect(Container container, List<JIntegerField> fields, List<JComboBox<?>> boxes) {
        for (Component c : container.getComponents()) {
            if (c instanceof JIntegerField field) {
                fields.add(field);
            } else if (c instanceof JComboBox<?> box) {
                boxes.add(box);
            } else if (c instanceof Container inner) {
                collect(inner, fields, boxes);
            }
        }
    }

    private static void onEdt(Runnable action) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(action);
    }
}
