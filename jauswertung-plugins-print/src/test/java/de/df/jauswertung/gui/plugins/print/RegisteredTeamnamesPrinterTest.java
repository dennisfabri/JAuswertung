package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_SWIMMER_DELETED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_GLIEDERUNG_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.awt.Component;
import java.awt.Container;

import javax.swing.JComboBox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.Mannschaft;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class RegisteredTeamnamesPrinterTest {

    private MannschaftWettkampf wk;
    private Mannschaft teamA;
    private RegisteredTeamnamesPrinter printer;

    @BeforeEach
    void setUp() {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, false, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        wk = new MannschaftWettkampf(regelwerk, new Strafen());
        teamA = wk.createMannschaft("Team A", true, "DLRG A", 0, "");
        wk.addSchwimmer(teamA);
        wk.addSchwimmer(wk.createMannschaft("Team B", true, "DLRG B", 0, ""));

        printer = new RegisteredTeamnamesPrinter(mock(IPluginManager.class), mock(SessionPlugin.class));
        update(REASON_LOAD_WK);
    }

    @Test
    void allOrganisationsAreSelectedInitially() {
        assertEquals(I18n.get("All"), organisation().getSelectedItem());
    }

    @Test
    void selectedOrganisationIsKeptWhenAnotherOneIsRemoved() {
        organisation().setSelectedItem("DLRG B");

        wk.removeSchwimmer(teamA);
        update(REASON_SWIMMER_DELETED | REASON_GLIEDERUNG_CHANGED);

        assertEquals("DLRG B", organisation().getSelectedItem());
    }

    private void update(long reason) {
        printer.dataUpdated(new UpdateEvent("", reason, null), wk, wk);
    }

    private JComboBox<?> organisation() {
        for (Component c : ((Container) printer.getPanel()).getComponents()) {
            if (c instanceof JComboBox<?> box) {
                return box;
            }
        }
        throw new AssertionError("organisation selection");
    }
}
