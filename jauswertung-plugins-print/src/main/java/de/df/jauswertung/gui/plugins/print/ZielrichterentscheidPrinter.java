package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.EnumSet;
import java.util.function.Consumer;
import java.util.LinkedList;
import java.util.Set;

import javax.swing.JFrame;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Zielrichterentscheid;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.util.ZielrichterentscheidUtils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

public class ZielrichterentscheidPrinter extends APrinter<Void> {

    public ZielrichterentscheidPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Zielrichterentscheide"));
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.of(Symbol.FILTER);
    }

    @Override
    public String getName() {
        return I18n.get("Zielrichterentscheide");
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        LinkedList<Zielrichterentscheid<ASchwimmer>>[] zes = ZielrichterentscheidUtils
                .checkZielrichterentscheide(filteredwk);
        boolean b = !zes[0].isEmpty();
        setAusgabeMoeglich(b);

        zeigeFilter(b && wk.isFilterActive());
    }

    @SuppressWarnings({})
    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(
                de.df.jauswertung.print.PrintableCreator.createZielrichterentscheidPrintable(core.getWettkampf()),
                core.getLastChangedDate(), true, I18n.get("Zielrichterentscheide"));
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    static boolean checkWettkampf(JFrame parent, AWettkampf wk) {
        LinkedList<Zielrichterentscheid<ASchwimmer>>[] zes = ZielrichterentscheidUtils.checkZielrichterentscheide(wk);
        if (zes[1].isEmpty()) {
            return true;
        }
        return DialogUtils.askAndWarn(parent, I18n.get("Print"), I18n.get("ZielrichterentscheideFehlerhaftDrucken"),
                I18n.get("ZielrichterentscheideFehlerhaftDrucken.Note"));
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Void> weiter) {
        if (checkWettkampf(controller.getWindow(), core.getFilteredWettkampf())) {
            super.requestSelection(ausgabe, weiter);
        }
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
