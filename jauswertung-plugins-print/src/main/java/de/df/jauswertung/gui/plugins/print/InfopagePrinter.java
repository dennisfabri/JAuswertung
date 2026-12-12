package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.daten.PropertyConstants.INFOPAGE;

import java.awt.print.Printable;

import javax.swing.JButton;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class InfopagePrinter extends APrinter<Void> {

    CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;

    public InfopagePrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Infopage"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu", "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        print = createPrintButton();
        preview = createPreviewButton();

        panel.add(preview, CC.xy(2, 2));
        panel.add(print, CC.xy(4, 2));
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Infopage");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        boolean b = true;
        String s = wk.getStringProperty(INFOPAGE);
        if ((s == null) || (s.length() == 0)) {
            b = false;
        }
        print.setEnabled(b);
        preview.setEnabled(b);
    }

    <T extends ASchwimmer> Printable getPrintable() {
        return PrintManager.getFinalPrintable(
                de.df.jauswertung.print.PrintableCreator.createInfoPagePrintable(core.getWettkampf()),
                core.getLastChangedDate(), true, I18n.get("Infopage"));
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
