package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.text.MessageFormat;
import java.util.function.Consumer;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JComponent;


import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.WertungsgruppenPruefung;
import de.df.jauswertung.print.ProtocolPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class ProtocolPrinter extends APrinter<Void> {

    private JLabel filter;
    private JLabel warning;

    public ProtocolPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("Protocol"));
        initGUI();
    }

    private void initGUI() {

        setAusgabeMoeglich(false);

        warning = new JLabel(IconManager.getSmallIcon("warn"));
        warning.setToolTipText(I18n.get("InputNotComplete"));
        warning.setVisible(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(filter, warning);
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
        warning.setVisible(b && !filteredwk.isCompetitionComplete());
        filter.setVisible(b && wk.isFilterActive());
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
