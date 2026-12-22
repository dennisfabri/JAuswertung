package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.Date;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.print.PenaltyCatalogPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class PenaltykatalogPrinter extends APrinter<Void> {

    public PenaltykatalogPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("PenaltyCatalog"));
    }

    @Override
    public String getName() {
        return I18n.get("PenaltyCatalog");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        // Nothing to do
    }

    Printable getPrintable() {
        return getPrintable(core.getWettkampf(), core.getLastChangedDate());
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    static Printable getPrintable(AWettkampf wk, Date date) {
        return PrintManager.getFinalPrintable(
                PrintManager.getHeaderPrintable(new PenaltyCatalogPrintable(wk), I18n.get("PenaltyCatalog")), date,
                true,
                I18n.get("PenaltyCatalog"));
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
