package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.PenaltyCatalogPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

class PenaltykatalogPrinter extends APrinter<Void> {

    CorePlugin core = null;

    private JPanel panel = null;

    public PenaltykatalogPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("PenaltyCatalog"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {

        panel = new JPanel(new FormLayout("4dlu:grow,fill:default,4dlu,fill:default," + "4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu"));

        JButton print = createPrintButton();

        JButton preview = createPreviewButton();

        panel.add(preview, CC.xy(4, 2));
        panel.add(print, CC.xy(6, 2));
    }


    @Override
    public JPanel getPanel() {
        return panel;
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
