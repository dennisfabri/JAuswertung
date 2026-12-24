package de.df.jauswertung.gui.plugins.input;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.laufliste.OWDisziplin;
import de.df.jauswertung.daten.laufliste.OWLauf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.zielrichterentscheid.MZielrichterentscheidPlugin;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPluginManager;

/**
 * Pins today's heat input before it moves into the service {@code core.zeiteingabe.ZeiteingabeService}: in
 * competitions without heats the time belongs to the discipline, in competitions with heats to the round.
 */
class PHeatInputPluginTest {

    private static final int LANE = 1;
    private static final int DISZIPLIN = 1;

    private EinzelWettkampf wk;
    private Teilnehmer schwimmer;
    private IPluginManager controller;
    private PHeatInputPlugin plugin;
    private JIntegerField input;

    private void competition(String formel) {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, formel);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, 4);
        schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        schwimmer.setDisciplineChoice(new boolean[] { true, true });
    }

    private Lauf<Teilnehmer> heat() {
        Lauf<Teilnehmer> lauf = wk.getLaufliste().add(Integer.MAX_VALUE);
        lauf.setSchwimmer(schwimmer, DISZIPLIN, LANE);
        return lauf;
    }

    private OWDisziplin<Teilnehmer> round(Lauf<Teilnehmer> lauf) {
        OWDisziplin<Teilnehmer> round = wk.getLauflisteOW().addDisziplin(0, true, DISZIPLIN, 0);
        round.laeufe.add(new OWLauf<>(wk, round.getId(), lauf));
        return round;
    }

    private void open() throws Exception {
        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), anyString());
        doReturn(mock(MZielrichterentscheidPlugin.class)).when(controller)
                .getPlugin(eq("de.df.jauswertung.zielrichterentscheid"), anyString());
        Zeiteingaben.provide(core, wk, controller);
        SwingUtilities.invokeAndWait(() -> {
            plugin = new PHeatInputPlugin();
            plugin.setController(controller, "test");
            List<JIntegerField> fields = new ArrayList<>();
            collect(plugin.getPanelInfos()[0].getPanel(), fields);
            input = fields.get(LANE);
        });
    }

    @Test
    void ohneLaeufeGehoertDieZeitZurDisziplin() throws Exception {
        competition(FormelILS.ID);
        heat();
        open();

        type("10000");

        assertEquals(6000, schwimmer.getZeit(DISZIPLIN));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, DISZIPLIN, plugin);
    }

    @Test
    void mitLaeufenGehoertDieZeitZurRundeUndDasEreignisNenntDieDisziplin() throws Exception {
        competition(FormelILSFinals.ID);
        OWDisziplin<Teilnehmer> round = round(heat());
        open();

        type("10000");

        assertEquals(6000, schwimmer.getZeit(round.getId()));
        assertEquals(0, schwimmer.getZeit(DISZIPLIN));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, DISZIPLIN, plugin);
    }

    private int askedOnFocusLost() throws Exception {
        AtomicInteger gefragt = new AtomicInteger();
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<DialogUtils> dialogs = mockStatic(DialogUtils.class)) {
                dialogs.when(() -> DialogUtils.askAndWarn(any(), anyString(), anyString(), anyString())).then(_ -> {
                    gefragt.incrementAndGet();
                    return true;
                });
                for (FocusListener listener : input.getFocusListeners()) {
                    listener.focusLost(new FocusEvent(input, FocusEvent.FOCUS_LOST));
                }
            }
        });
        return gefragt.get();
    }

    @Test
    void nachEinerZeitSchnellerAlsDerRekordWirdBeimVerlassenGefragt() throws Exception {
        competition(FormelDLRG2007.ID);
        heat();
        open();
        type("5900");

        assertEquals(1, askedOnFocusLost());
    }

    @Test
    void nachEinerZeitLangsamerAlsDerRekordWirdBeimVerlassenNichtGefragt() throws Exception {
        competition(FormelDLRG2007.ID);
        heat();
        open();
        type("10001");

        assertEquals(0, askedOnFocusLost());
    }

    private void type(String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> input.setText(text));
        for (int i = 0; i < 3; i++) {
            SwingUtilities.invokeAndWait(() -> {
            });
        }
    }

    private static void collect(Container container, List<JIntegerField> fields) {
        for (Component c : container.getComponents()) {
            if (c instanceof JIntegerField field) {
                fields.add(field);
            } else if (c instanceof Container inner) {
                collect(inner, fields);
            }
        }
    }
}
