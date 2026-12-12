package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JComponent;


import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.print.StatisticsPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

class StatisticsPrinter extends APrinter<Void> {

    private JLabel filter;

    public StatisticsPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("Statistics"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

    }

    @SuppressWarnings("rawtypes")
    void checkMeldungen(AWettkampf wk, AWettkampf filteredwk) {
        boolean b = filteredwk.hasSchwimmer();
        setAusgabeMoeglich(b);
        filter.setVisible(b && wk.isFilterActive());
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(filter);
    }

    @Override
    public String getName() {
        return I18n.get("Statistics");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkMeldungen(wk, filteredwk);
    }

    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(new StatisticsPrintable<>(core.getFilteredWettkampf()),
                core.getLastChangedDate(),
                I18n.get("Statistics"), I18n.get("Statistics"));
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
