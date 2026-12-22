package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_PENALTY;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.awt.Component;
import java.awt.Container;

import javax.swing.JButton;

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

class ListOfMedalsPerDisciplinePrinterTest {

    private EinzelWettkampf wk;

    @BeforeEach
    void setUp() {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Altersklasse ak = new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
        ak.setEinzelwertung(true);
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, ak);

        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, ""));
    }

    @Test
    void ageGroupsWithoutMedalsAreNotPrinted() {
        assertTrue(ListOfMedalsPerDisciplinePrinter.medalTables(wk).isEmpty());
    }

    @Test
    void unrelatedUpdateKeepsPrintingEnabled() {
        ListOfMedalsPerDisciplinePrinter printer = new ListOfMedalsPerDisciplinePrinter(mock(IPluginManager.class),
                mock(SessionPlugin.class));
        printer.checkMeldungen(wk, REASON_LOAD_WK);

        printer.checkMeldungen(wk, REASON_PENALTY);

        assertTrue(button(printer, "Print").isEnabled());
    }

    private static JButton button(ListOfMedalsPerDisciplinePrinter printer, String key) {
        for (Component c : ((Container) printer.getPanel()).getComponents()) {
            if (c instanceof JButton b && I18n.get(key).equals(b.getText())) {
                return b;
            }
        }
        throw new AssertionError(key);
    }
}
