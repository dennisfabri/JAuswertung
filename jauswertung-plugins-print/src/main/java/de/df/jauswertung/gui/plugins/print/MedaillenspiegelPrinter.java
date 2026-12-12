package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.JComponent;


import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jutils.gui.jtable.JTableUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.JTablePrintable;

class MedaillenspiegelPrinter extends APrinter<Void> {

    private JLabel filter;

    public MedaillenspiegelPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("OverviewOfMedals"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

    }

    @SuppressWarnings("rawtypes")
    void checkMeldungen(AWettkampf wk) {
        boolean b = wk.hasSchwimmer() && !wk.isHeatBased();
        setAusgabeMoeglich(b);
        filter.setVisible(b && core.getWettkampf().isFilterActive());
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(filter);
    }

    @Override
    public String getName() {
        return I18n.get("OverviewOfMedals");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkMeldungen(filteredwk);
    }

    Printable getPrintable() {
        MedalTableModel model = new MedalTableModel(
                CompetitionUtils.generateMedaillenspiegel(core.getFilteredWettkampf()));
        JTable result = EDTUtils.executeOnEDTwithReturn(() -> {
            JTable table = new JTable(model);
            JTableUtils.setAlignmentRenderer(table, new int[] { SwingConstants.RIGHT, SwingConstants.LEFT },
                    SwingConstants.CENTER);
            JTableUtils.setPreferredCellWidths(table);
            return table;
        });
        return PrintManager.getFinalPrintable(
                PrintManager.getPrintable(result, (String) null, JTablePrintable.OPT_ALL, true, true),
                core.getLastChangedDate(),
                getName(), getName());
    }

    @Override
    protected Void captureSelection() {
        return null;
    }

    @Override
    protected Printable create(Void selection) {
        return getPrintable();
    }
}
