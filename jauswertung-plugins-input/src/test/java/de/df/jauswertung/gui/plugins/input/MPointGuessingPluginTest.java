package de.df.jauswertung.gui.plugins.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.timeout;

import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JDialog;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;

import de.df.jauswertung.core.session.ModelChange;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jutils.plugin.IPluginManager;

class MPointGuessingPluginTest {

    @Test
    void dasSchaetzenDerPunkteIstAlsAenderungMarkiertUndWirdDanachGemeldet() throws Exception {
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        Teilnehmer schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        schwimmer.setMeldezeiten(new int[] { 7000 });

        AtomicReference<Double> beimBeginn = new AtomicReference<>();
        AtomicReference<Double> beimEnde = new AtomicReference<>();
        ModelChange change = mock(ModelChange.class);
        doAnswer(_ -> {
            beimEnde.set(schwimmer.getMeldepunkte(0));
            return null;
        }).when(change).close();
        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doAnswer(_ -> {
            beimBeginn.set(schwimmer.getMeldepunkte(0));
            return change;
        }).when(core).startModelChange();
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), any());
        MPointGuessingPlugin plugin = new MPointGuessingPlugin();
        plugin.setController(controller, "uid");

        try (MockedConstruction<?> _ = mockConstruction(statusDialog(),
                (dialog, _) -> doReturn(true).when((JDialog) dialog).isVisible())) {
            plugin.guessPoints();
        }

        InOrder order = inOrder(change, controller);
        order.verify(change, timeout(10000)).close();
        order.verify(controller, timeout(10000)).sendDataUpdateEvent(any(), anyLong(), any());
        assertEquals(0, beimBeginn.get(), 0.001);
        assertTrue(beimEnde.get() > 0);
    }

    private static Class<?> statusDialog() throws ClassNotFoundException {
        return Class.forName(MPointGuessingPlugin.class.getName() + "$JStatusDialog");
    }
}
