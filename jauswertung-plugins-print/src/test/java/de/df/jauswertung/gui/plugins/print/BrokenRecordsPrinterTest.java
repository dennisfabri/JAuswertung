package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_PENALTY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.awt.Component;
import java.awt.Container;

import javax.swing.JComboBox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.plugin.IPluginManager;

class BrokenRecordsPrinterTest {

    private EinzelWettkampf wk;
    private BrokenRecordsPrinter printer;

    @BeforeEach
    void setUp() {
        Regelwerk regelwerk = new Regelwerk(2, true, FormelILS.ID);
        for (int x = 0; x < 2; x++) {
            Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
            regelwerk.setAk(x, new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, false));
        }
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 1, ""));

        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doReturn(wk).when(core).getFilteredWettkampf();
        printer = new BrokenRecordsPrinter(mock(IPluginManager.class), core);
        printer.checkMeldungen(wk, REASON_LOAD_WK);
        ageGroup().setSelectedIndex(1);
    }

    @Test
    void unrelatedUpdateKeepsTheAgeGroupSelection() {
        printer.checkMeldungen(wk, REASON_PENALTY);

        assertEquals("AK 1", ageGroup().getSelectedItem());
    }

    @Test
    void unrelatedUpdateKeepsTheAgeGroupSelectable() {
        printer.checkMeldungen(wk, REASON_PENALTY);

        assertTrue(ageGroup().isEnabled());
    }

    private JComboBox<?> ageGroup() {
        for (Component c : ((Container) printer.getPanel()).getComponents()) {
            if (c instanceof JComboBox<?> box && box.getItemCount() > 0
                    && I18n.get("All").equals(box.getItemAt(box.getItemCount() - 1))) {
                return box;
            }
        }
        throw new AssertionError("age group selection");
    }
}
