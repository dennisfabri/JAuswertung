package de.df.jauswertung.gui.plugins.zulassung;

import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doAnswer;

import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.MockedStatic;

import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.daten.Qualifikation;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.plugin.IPluginManager;

class JZulassungWizardTest {

    @Test
    void dieZulassungIstAlsAenderungMarkiertUndWirdDanachGemeldet() throws Exception {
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
        AtomicReference<Qualifikation> beimBeginn = new AtomicReference<>();
        AtomicReference<Qualifikation> beimEnde = new AtomicReference<>();
        doAnswer(_ -> {
            beimBeginn.set(schwimmer.getQualifikation());
            return aenderung;
        }).when(core).beginneModellaenderung();
        doAnswer(_ -> {
            beimEnde.set(schwimmer.getQualifikation());
            return null;
        }).when(aenderung).close();
        IPluginManager controller = mock(IPluginManager.class);

        SwingUtilities.invokeAndWait(() -> {
            JFrame fenster = new JFrame();
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class)) {
                JZulassungWizard wizard = new JZulassungWizard(fenster, core, controller);
                wizard.finishZulassung();
                wizard.dispose();
            }
            fenster.dispose();
        });

        InOrder reihenfolge = inOrder(aenderung, controller);
        reihenfolge.verify(aenderung).close();
        reihenfolge.verify(controller).sendDataUpdateEvent(any(), anyLong(), any(), any(), any());
        assertEquals(Qualifikation.OFFEN, beimBeginn.get());
        assertEquals(Qualifikation.QUALIFIZIERT, beimEnde.get());
    }
}
