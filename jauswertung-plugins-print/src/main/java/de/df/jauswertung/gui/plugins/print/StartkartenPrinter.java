package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JComponent;


import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.StartkartenPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PageMode;

class StartkartenPrinter extends APrinter<StartkartenPrinter.Optionen> {

    private JComboBox<String> pages;
    private JCheckBox etime;

    public StartkartenPrinter(IPluginManager window) {
        super(window, I18n.get("Startkarten"));
        initGUI();
    }

    private void initGUI() {

        etime = new JCheckBox(I18n.get("ElektronischeZeitnahme"));

        pages = new JComboBox<>(new String[] { "1", "2", "4" });
        pages.setSelectedIndex(2);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(etime, pages, new JLabel(I18n.get("PerPage")));
    }

    @Override
    public String getName() {
        return I18n.get("Startkarten");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        // Nothing to do
    }

    Printable getPrintable(PageMode mode, boolean withEtime) {
        StartkartenPrintable sp = new StartkartenPrintable((AWettkampf[]) null, mode, false, true, 0, 0);
        sp.setEtime(withEtime);
        return sp;
    }

    private PageMode getMode() {
        return switch (pages.getSelectedIndex()) {
            case 0 -> PageMode.ONE_PER_PAGE;
            case 1 -> PageMode.TWO_PER_PAGE;
            default -> PageMode.FOUR_PER_PAGE;
        };
    }

    record Optionen(PageMode seitenmodus, boolean elektronischeZeitnahme) {
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(getMode(), etime.isSelected());
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.seitenmodus(), selection.elektronischeZeitnahme());
    }
}
