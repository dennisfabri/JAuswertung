package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.text.MessageFormat;
import java.util.EnumSet;
import java.util.function.Consumer;
import java.util.Set;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.gui.util.WertungsgruppenPruefung;
import de.df.jauswertung.print.ProtocolPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

public class ProtocolPrinter extends APrinter<Void> {

    public ProtocolPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Protocol"));
        initGUI();
    }

    private void initGUI() {

        setAusgabeMoeglich(false);
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.allOf(Symbol.class);
    }

    @Override
    public String getName() {
        return I18n.get("Protocol");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        boolean b = filteredwk.hasSchwimmer();
        setAusgabeMoeglich(b);
        zeigeUnvollstaendig(b && !filteredwk.isCompetitionComplete());
        zeigeFilter(b && wk.isFilterActive());
    }

    <T extends ASchwimmer> Printable getPrintable() {
        AWettkampf<T> wk = core.getFilteredWettkampf();
        return PrintManager.getFinalPrintable(new ProtocolPrintable<>(wk), wk.getLastChangedDate(),
                new MessageFormat(I18n.get("Protocol")),
                I18n.get("Protocol"));
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Void> weiter) {
        if (!ZielrichterentscheidPrinter.checkWettkampf(controller.getWindow(), core.getWettkampf())) {
            return;
        }
        if (!WertungsgruppenPruefung.pruefe(controller.getWindow(), core.getFilteredWettkampf())) {
            return;
        }
        super.requestSelection(ausgabe, weiter);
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
