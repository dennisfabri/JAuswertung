package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.print.PrintUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class LaufuebersichtPrinter extends APrinter<Void> {

    public LaufuebersichtPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Heatoverview"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);

    }

    void checkLaufliste() {
        AWettkampf<?> wk = core.getWettkampf();

        boolean b = false;
        if (!wk.isHeatBased() && wk.hasSchwimmer()) {
            if ((wk.getLaufliste() != null) && (wk.getLaufliste().getLaufliste() != null)) {
                b = PrintUtils.hasLaufuebersicht(wk);
            }
        }
        setAusgabeMoeglich(b);
    }

    @Override
    public String getName() {
        return I18n.get("Heatoverview");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkLaufliste();
    }

    Printable getPrintable() {
        return PrintManager.getFinalPrintable(PrintUtils.getLaufuebersicht(core.getWettkampf()),
                core.getLastChangedDate(), I18n.get("Heatoverview"),
                I18n.get("Heatoverview"));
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
