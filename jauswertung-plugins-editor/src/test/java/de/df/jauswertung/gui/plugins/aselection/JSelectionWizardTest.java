package de.df.jauswertung.gui.plugins.aselection;

import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.awt.GraphicsEnvironment;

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
import de.df.jutils.plugin.IPluginManager;

class JSelectionWizardTest {

    @Test
    void dieAuswahlIstAlsAenderungMarkiertUndWirdDanachGemeldet() throws Exception {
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
        ISelection auswahl = mock(ISelection.class);
        AMSelectionPlugin plugin = mock(AMSelectionPlugin.class);
        doReturn(auswahl).when(plugin).getSelection();
        IPluginManager controller = mock(IPluginManager.class);

        SwingUtilities.invokeAndWait(() -> {
            JFrame fenster = new JFrame();
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class)) {
                JSelectionWizard wizard = new JSelectionWizard(fenster, plugin, core, controller, "Dopingkontrolle",
                        "Test");
                wizard.finishSelection();
                wizard.dispose();
            }
            fenster.dispose();
        });

        InOrder reihenfolge = inOrder(core, auswahl, aenderung, controller);
        reihenfolge.verify(core).beginneModellaenderung();
        reihenfolge.verify(auswahl).setValue(schwimmer, false);
        reihenfolge.verify(aenderung).close();
        reihenfolge.verify(controller).sendDataUpdateEvent(any(), anyLong(), any());
    }
}
