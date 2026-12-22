package de.df.jauswertung.gui.plugins.print;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.awt.Component;
import java.awt.Container;

import javax.swing.JComboBox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Startunterlagen;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.api.PrintableCreator;

class StartpassPrinterTest {

    private static final int ORDER_HEAT = 4;

    private SessionPlugin core;
    private StartpassPrinter printer;

    @BeforeEach
    void setUp() {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        Teilnehmer t = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, "");
        t.setStartunterlagen(Startunterlagen.PRUEFEN);
        wk.addSchwimmer(t);

        core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doReturn(wk).when(core).getFilteredWettkampf();
        printer = new StartpassPrinter(mock(IPluginManager.class), core);
        order().setSelectedIndex(ORDER_HEAT);
    }

    @Test
    void printWithHeatOrderPrints() {
        try (MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
            printer.print();

            executor.verify(() -> PrintExecutor.print(any(PrintableCreator.class), anyString(), anyBoolean(), any()));
        }
    }

    @Test
    void heatOrderRespectsTheFilter() {
        printer.getTable();

        verify(core, never()).getWettkampf();
    }

    private JComboBox<?> order() {
        for (Component c : ((Container) printer.getPanel()).getComponents()) {
            if (c instanceof JComboBox<?> box) {
                return box;
            }
        }
        throw new AssertionError("order selection");
    }
}
