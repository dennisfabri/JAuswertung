package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.awt.Component;
import java.util.stream.Stream;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.editor.WarningPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.core.JResultsSelectionButton;
import de.df.jauswertung.gui.util.JWarnsymbolPanel;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class ResultsWithDetailedFilterPrinterTest {

    private final SessionPlugin core = mock(SessionPlugin.class);
    private EinzelWettkampf wk;
    private ResultsWithDetailedFilterPrinter drucker;
    private Component unvollstaendig;
    private JResultsSelectionButton freigabe;

    @BeforeEach
    void drucker() throws Exception {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        when(core.getFilteredWettkampf()).thenAnswer(i -> wk);
        SwingUtilities.invokeAndWait(() -> {
            drucker = new ResultsWithDetailedFilterPrinter(mock(IPluginManager.class), core, mock(WarningPlugin.class));
            JPanel panel = drucker.getPanel();
            unvollstaendig = panel.getComponent(1);
            freigabe = Stream.of(panel.getComponents()).filter(JResultsSelectionButton.class::isInstance)
                    .map(JResultsSelectionButton.class::cast).findFirst().orElseThrow();
        });
    }

    private void datenGeaendert() throws Exception {
        SwingUtilities.invokeAndWait(() -> drucker.dataUpdated(new UpdateEvent("", -1L, null), wk, wk));
    }

    @Test
    void ohneTeilnehmerWarnenWederSymbolNochFreigabeknopf() throws Exception {
        datenGeaendert();

        assertFalse(unvollstaendig.isVisible());
        assertFalse(JWarnsymbolPanel.hatWarnung(freigabe));
    }

    @Test
    void ohneFreigabeWarntNurDerFreigabeknopf() throws Exception {
        wk.addSchwimmer(wk.createTeilnehmer("", "Name", "Vorname", 2000, false, "Gliederung", 0, ""));

        datenGeaendert();

        assertFalse(unvollstaendig.isVisible());
        assertTrue(JWarnsymbolPanel.hatWarnung(freigabe));
    }

    @Test
    void ohneWertungsgruppeWirdDerWettkampfNichtKopiert() throws Exception {
        wk.addSchwimmer(wk.createTeilnehmer("", "Name", "Vorname", 2000, false, "Gliederung", 0, ""));

        datenGeaendert();

        verify(core, never()).getFilteredWettkampf();
    }
}
