package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.PrintUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

class LaufuebersichtPrinter extends APrinter<Void> {

    private JPanel panel;

    public LaufuebersichtPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("Heatoverview"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);

        FormLayout layout = new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu", "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        panel.add(getPreviewButton(), CC.xy(2, 2));
        panel.add(getPrintButton(), CC.xy(4, 2));
    }

    void checkLaufliste() {
        AWettkampf<?> wk = core.getWettkampf();

        boolean b = false;
        if (!wk.isHeatBased() && wk.hasSchwimmer()) {
            if ((wk.getLaufliste() != null) && (wk.getLaufliste().getLaufliste() != null)) {
                b = PrintUtils.hasLaufuebersicht(wk);
            }
        }
        setAusgabeMoeglich(b);
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Heatoverview");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkLaufliste();
    }

    Printable getPrintable() {
        return PrintManager.getFinalPrintable(PrintUtils.getLaufuebersicht(core.getWettkampf()),
                core.getLastChangedDate(), I18n.get("Heatoverview"),
                I18n.get("Heatoverview"));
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
