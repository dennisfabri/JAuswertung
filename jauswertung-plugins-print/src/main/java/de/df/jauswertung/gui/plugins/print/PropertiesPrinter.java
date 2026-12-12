package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.print.PropertiesTableCreator;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

class PropertiesPrinter extends APrinter<Void> {

    CorePlugin core = null;

    private JLabel filter;
    private JPanel panel = null;

    public PropertiesPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("CompetitionInformation"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {

        panel = new JPanel(new FormLayout("4dlu:grow,fill:default,4dlu,fill:default," + "4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu"));

        JButton print = createPrintButton();

        JButton preview = createPreviewButton();

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        panel.add(filter, CC.xy(2, 2));
        panel.add(preview, CC.xy(4, 2));
        panel.add(print, CC.xy(6, 2));
    }


    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("CompetitionInformation");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        filter.setVisible(wk.isFilterActive());
    }

    @SuppressWarnings({})
    Printable getPrintable() {
        return PrintManager.getFinalPrintable(PropertiesTableCreator.getPrintable(core.getWettkampf()),
                core.getLastChangedDate(),
                I18n.get("CompetitionInformation"), I18n.get("CompetitionInformation"));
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
