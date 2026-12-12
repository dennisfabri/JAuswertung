package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;



import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class BestzeitenPrinter extends APrinter<Void> {


    public BestzeitenPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("SchnellsteZeiten"));
        initGUI();
    }

    private void initGUI() {
    }

    @Override
    public String getName() {
        return I18n.get("SchnellsteZeiten");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        boolean b = wk.hasBestTimes();
        setAusgabeMoeglich(b);
    }

    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(
                de.df.jauswertung.print.PrintableCreator.createBestzeitenPrintable(core.getWettkampf()),
                core.getLastChangedDate(), I18n.get("SchnellsteZeiten"),
                I18n.get("SchnellsteZeiten"));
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
