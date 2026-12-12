package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JComponent;


import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.FehlermeldekartenPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PageMode;

class FehlermeldekartenPrinter extends APrinter<PageMode> {

    private JComboBox pages;

    public FehlermeldekartenPrinter(IPluginManager parent) {
        super(parent, I18n.get("Fehlermeldekarten"));
        initGUI();
    }

    private void initGUI() {

        pages = new JComboBox(new String[]{"1", "2", "4"});
        pages.setSelectedIndex(2);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(pages, new JLabel(I18n.get("PerPage")));
    }

    @Override
    public String getName() {
        return I18n.get("Fehlermeldekarten");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        // Nothing to do
    }

    private PageMode getMode() {
        return switch (pages.getSelectedIndex()) {
            case 0 -> PageMode.ONE_PER_PAGE;
            case 1 -> PageMode.TWO_PER_PAGE;
            default -> PageMode.FOUR_PER_PAGE;
        };
    }

    @Override
    protected PageMode captureSelection() {
        return getMode();
    }

    @Override
    protected Printable create(PageMode selection) {
        return new FehlermeldekartenPrintable(selection);
    }
}
