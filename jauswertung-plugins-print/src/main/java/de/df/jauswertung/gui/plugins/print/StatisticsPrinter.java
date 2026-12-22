package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.EnumSet;
import java.util.Set;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.print.StatisticsPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class StatisticsPrinter extends APrinter<Void> {

    public StatisticsPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Statistics"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.of(Symbol.FILTER);
    }

    @SuppressWarnings("rawtypes")
    void checkMeldungen(AWettkampf wk, AWettkampf filteredwk) {
        boolean b = filteredwk.hasSchwimmer();
        setAusgabeMoeglich(b);
        zeigeFilter(b && wk.isFilterActive());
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
