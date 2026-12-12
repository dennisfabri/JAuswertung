package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;



import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.RulebookSettingsPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class RulebookPrinter extends APrinter<Void> {


    public RulebookPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("RulebookSettings"));
        initGUI();
    }

    private void initGUI() {
    }

    @Override
    public String getName() {
        return I18n.get("RulebookSettings");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        // Nothing to do
    }

    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(new RulebookSettingsPrintable(core.getWettkampf().getRegelwerk(), false),
                core.getLastChangedDate(), I18n.get("RulebookSettings"),
                I18n.get("RulebookSettings"));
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
