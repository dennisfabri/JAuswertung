package de.df.jauswertung.gui.plugins.input;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.awt.Component;
import java.awt.Container;
import java.util.LinkedList;

import javax.swing.JComboBox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.api.PrintableCreator;

class PResulttablePluginTest {

    private static final int MALE = 1;

    private PResulttablePlugin plugin;
    private Container panel;

    @BeforeEach
    void setUp() {
        open(competition(FormelILS.ID));
    }

    private static EinzelWettkampf competition(String formel) {
        Regelwerk regelwerk = new Regelwerk(2, true, formel);
        for (int x = 0; x < 2; x++) {
            Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1), new Disziplin("B", 1, 50, 1) };
            Altersklasse ak = new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, false);
            ak.setEinzelwertung(true);
            regelwerk.setAk(x, ak);
        }
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 1, ""));
        return wk;
    }

    private void open(EinzelWettkampf wk) {
        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doReturn(wk).when(core).getFilteredWettkampf();
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), anyString());

        plugin = new PResulttablePlugin();
        plugin.setController(controller, "test");
        panel = plugin.getPanelInfos()[0].getPanel();
    }

    @Test
    void printsTheShownAgeGroup() {
        comboBox(0).setSelectedIndex(1);
        comboBox(1).setSelectedIndex(MALE);

        assertArrayEquals(new boolean[][] { { false, false }, { false, true } }, printedSelection());
    }

    @Test
    void printsTheShownDisciplineOfAHeatBasedCompetition() {
        open(competition(FormelILSFinals.ID));
        comboBox(0).setSelectedIndex(1);
        comboBox(1).setSelectedIndex(MALE);
        comboBox(2).setSelectedIndex(1);
        JComboBox<?> round = comboBox(3);
        round.setSelectedIndex(round.getItemCount() - 1);

        assertArrayEquals(new boolean[][] { { false, false }, { false, true } }, printedSelection());
    }

    @Test
    void previewShowsTheShownAgeGroup() {
        comboBox(0).setSelectedIndex(1);
        comboBox(1).setSelectedIndex(MALE);

        assertArrayEquals(new boolean[][] { { false, false }, { false, true } }, previewedSelection());
    }

    private boolean[][] printedSelection() {
        ArgumentCaptor<PrintableCreator> creator = ArgumentCaptor.forClass(PrintableCreator.class);
        try (MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
            plugin.print();
            executor.verify(() -> PrintExecutor.print(creator.capture(), anyString(), any()));
        }
        return selectionOf(creator.getValue());
    }

    private boolean[][] previewedSelection() {
        ArgumentCaptor<PrintableCreator> creator = ArgumentCaptor.forClass(PrintableCreator.class);
        try (MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
            plugin.preview();
            executor.verify(() -> PrintExecutor.preview(any(), creator.capture(), anyString(), any(), anyList()));
        }
        return selectionOf(creator.getValue());
    }

    private static boolean[][] selectionOf(PrintableCreator creator) {
        ArgumentCaptor<boolean[][]> selection = ArgumentCaptor.forClass(boolean[][].class);
        try (MockedStatic<PrintUtils> printUtils = mockStatic(PrintUtils.class)) {
            printUtils.when(() -> PrintUtils.getFullResultsPrintable(any(), any(), anyBoolean(), anyBoolean(), anyInt()))
                    .thenReturn(new LinkedList<>());
            creator.create();
            printUtils.verify(() -> PrintUtils.getFullResultsPrintable(selection.capture(), any(), anyBoolean(),
                    anyBoolean(), anyInt()));
        }
        return selection.getValue();
    }

    private JComboBox<?> comboBox(int index) {
        int found = 0;
        for (Component c : panel.getComponents()) {
            if (c instanceof JComboBox<?> box && found++ == index) {
                return box;
            }
        }
        throw new AssertionError("combo box " + index);
    }
}
