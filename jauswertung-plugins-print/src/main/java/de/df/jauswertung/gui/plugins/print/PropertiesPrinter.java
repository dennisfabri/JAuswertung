package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.EnumSet;
import java.util.Set;



import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.PropertiesTableCreator;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

class PropertiesPrinter extends APrinter<Void> {


    public PropertiesPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("CompetitionInformation"));
        initGUI();
    }

    private void initGUI() {
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.of(Symbol.FILTER);
    }


    @Override
    public String getName() {
        return I18n.get("CompetitionInformation");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        zeigeFilter(wk.isFilterActive());
    }

    @SuppressWarnings({})
    Printable getPrintable() {
        return PrintManager.getFinalPrintable(PropertiesTableCreator.getPrintable(core.getWettkampf()),
                core.getLastChangedDate(),
                I18n.get("CompetitionInformation"), I18n.get("CompetitionInformation"));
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
