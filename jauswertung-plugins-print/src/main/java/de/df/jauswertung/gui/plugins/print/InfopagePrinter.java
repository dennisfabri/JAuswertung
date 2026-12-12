package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.daten.PropertyConstants.INFOPAGE;

import java.awt.print.Printable;



import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class InfopagePrinter extends APrinter<Void> {


    public InfopagePrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("Infopage"));
        initGUI();
    }

    private void initGUI() {
    }

    @Override
    public String getName() {
        return I18n.get("Infopage");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        boolean b = true;
        String s = wk.getStringProperty(INFOPAGE);
        if ((s == null) || (s.length() == 0)) {
            b = false;
        }
        setAusgabeMoeglich(b);
    }

    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(
                de.df.jauswertung.print.PrintableCreator.createInfoPagePrintable(core.getWettkampf()),
                core.getLastChangedDate(), true, I18n.get("Infopage"));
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
