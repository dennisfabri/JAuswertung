package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.LinkedList;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Zielrichterentscheid;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.util.ZielrichterentscheidUtils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class ZielrichterentscheidPrinter extends APrinter<Void> {

    CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;
    private JLabel filter;

    public ZielrichterentscheidPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Zielrichterentscheide"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        print = createPrintButton();
        preview = createPreviewButton();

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
        return I18n.get("Zielrichterentscheide");
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        LinkedList<Zielrichterentscheid<ASchwimmer>>[] zes = ZielrichterentscheidUtils
                .checkZielrichterentscheide(filteredwk);
        boolean b = !zes[0].isEmpty();
        print.setEnabled(b);
        preview.setEnabled(b);

        filter.setVisible(b && wk.isFilterActive());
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
