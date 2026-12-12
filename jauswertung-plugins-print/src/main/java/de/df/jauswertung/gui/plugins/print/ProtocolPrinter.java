package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.text.MessageFormat;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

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

    CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JLabel filter;
    private JButton preview;
    private JLabel warning;

    public ProtocolPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Protocol"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout(
                "4dlu:grow,fill:default,4dlu,fill:default," + "4dlu,fill:default,4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        print = createPrintButton();
        preview = createPreviewButton();

        print.setEnabled(false);
        preview.setEnabled(false);

        warning = new JLabel(IconManager.getSmallIcon("warn"));
        warning.setToolTipText(I18n.get("InputNotComplete"));
        warning.setVisible(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        panel.add(filter, CC.xy(2, 2));
        panel.add(warning, CC.xy(4, 2));
        panel.add(preview, CC.xy(6, 2));
        panel.add(print, CC.xy(8, 2));
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Protocol");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        boolean b = filteredwk.hasSchwimmer();
        print.setEnabled(b);
        preview.setEnabled(b);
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
