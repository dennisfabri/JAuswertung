package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.gui.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_LAUF_LIST_CHANGED;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_NEW_WK;

import java.awt.print.Printable;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.TableHeatUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

class LaufeinteilungKompaktPrinter extends APrinter<Void> {

    private CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;

    public LaufeinteilungKompaktPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("HeatarrangementCompact"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        print = createPrintButton();
        print.setEnabled(false);

        preview = createPreviewButton();
        preview.setEnabled(false);

        FormLayout layout = new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu", "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        panel.add(preview, CC.xy(2, 2));
        panel.add(print, CC.xy(4, 2));
    }

    void checkLaufliste() {
        AWettkampf<?> wk = core.getWettkampf();
        boolean b = wk.hasSchwimmer() && wk.hasLaufliste() && !wk.isHeatBased();
        if (b) {
            b = TableHeatUtils.checkLaufeinteilungKompaktTabellen(wk);
        }
        print.setEnabled(b);
        preview.setEnabled(b);
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("HeatarrangementCompact");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        if (due.isReason(REASON_LAUF_LIST_CHANGED | REASON_FILTERS_CHANGED | REASON_LOAD_WK | REASON_NEW_WK)) {
            checkLaufliste();            
        }
    }

    Printable getPrintable() {
        try {
            JTable[] tables = TableHeatUtils.getLaufeinteilungKompaktTabellen(core.getWettkampf());
            Printable internal = LaufTabellenPrintable.aus(tables);
            return PrintManager.getFinalPrintable(internal, core.getLastChangedDate(), I18n.get("Heatarrangement"),
                    I18n.get("Heatarrangement"));
        } catch (Exception t) {
            t.printStackTrace();
        }
        return null;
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
