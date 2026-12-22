package de.df.jauswertung.gui.plugins.heats;

import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.timeout;

import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.MockedStatic;

import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.plugin.IFeature;

class JNewHeatsWizardTest {

    @Test
    void dasErzeugenDerLaeufeIstAlsAenderungMarkiertUndWirdDanachGemeldet() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        Teilnehmer schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        Modellaenderung aenderung = mock(Modellaenderung.class);
        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doReturn(aenderung).when(core).beginneModellaenderung();
        AtomicInteger beimEnde = new AtomicInteger();
        doAnswer(_ -> {
            beimEnde.set(wk.getLaufliste().getLaufliste().size());
            return null;
        }).when(aenderung).close();
        IFeature quelle = mock(IFeature.class);

        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class)) {
                new JNewHeatsWizard<Teilnehmer>(new JFrame(), quelle, core).finish();
            }
        });

        InOrder reihenfolge = inOrder(core, aenderung, quelle);
        reihenfolge.verify(core, timeout(10000)).beginneModellaenderung();
        reihenfolge.verify(aenderung, timeout(10000)).close();
        reihenfolge.verify(quelle, timeout(10000)).sendDataUpdateEvent(any(), anyLong());
        assertEquals(1, beimEnde.get());
    }
}
