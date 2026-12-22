package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.print.RefereesPrintableCreator;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

public class RefereePrinter extends APrinter<Void> {

    public RefereePrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Referees"));
    }

    @Override
    public String getName() {
        return I18n.get("Referees");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        boolean b = (wk.getKampfrichterverwaltung() != null);
        setAusgabeMoeglich(b);
    }

    @SuppressWarnings({})
    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(RefereesPrintableCreator.createRefereesPrintable(core.getWettkampf()),
                core.getLastChangedDate(), true,
                I18n.get("Referees"));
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
