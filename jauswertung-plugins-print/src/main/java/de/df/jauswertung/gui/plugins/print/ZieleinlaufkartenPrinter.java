package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.ZieleinlaufkartenPrintable;
import de.df.jutils.gui.layout.FormLayoutUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PageMode;

class ZieleinlaufkartenPrinter extends APrinter<PageMode> {


    private JPanel panel;
    private JComboBox pages;

    public ZieleinlaufkartenPrinter(IPluginManager parent) {
        super(parent, I18n.get("Zieleinlaufkarten"));
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout(
                "4dlu:grow,fill:default,4dlu,fill:default," + "4dlu,fill:default,4dlu,fill:default,4dlu",
                FormLayoutUtils.createLayoutString(1));
        panel = new JPanel(layout);

        JButton empty = createPrintButton();
        JButton preview = createPreviewButton();

        pages = new JComboBox(new String[] { "1", "2", "4" });
        pages.setSelectedIndex(2);

        panel.add(pages, CC.xy(2, 2));
        panel.add(new JLabel(I18n.get("PerPage")), CC.xy(4, 2));
        panel.add(preview, CC.xy(6, 2));
        panel.add(empty, CC.xy(8, 2));
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Zieleinlaufkarten");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        // Nothing to do
    }

    @SuppressWarnings("rawtypes")
    Printable getPrintable(PageMode mode) {
        return new ZieleinlaufkartenPrintable(mode);
    }

    private PageMode getMode() {
        switch (pages.getSelectedIndex()) {
        case 0:
            return PageMode.ONE_PER_PAGE;
        case 1:
            return PageMode.TWO_PER_PAGE;
        default:
            return PageMode.FOUR_PER_PAGE;
        }
    }

    @Override
    protected PageMode captureSelection() {
        return getMode();
    }

    @Override
    protected Printable create(PageMode selection) {
        return getPrintable(selection);
    }
}
