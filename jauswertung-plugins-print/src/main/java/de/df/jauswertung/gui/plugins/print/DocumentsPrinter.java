package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.print.util.GraphUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class DocumentsPrinter extends APrinter<boolean[][]> {

    CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;

    private JLabel warning = null;
    private JLabel filter = null;

    public DocumentsPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Documents"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout(
                "4dlu:grow,fill:default,4dlu,fill:default,4dlu," + "fill:default,4dlu,fill:default,4dlu",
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
        return I18n.get("Documents");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        Object o = filteredwk.getProperty(PropertyConstants.URKUNDE);
        boolean b = (o != null) && filteredwk.hasSchwimmer() && !wk.isHeatBased();
        /*
         * if (b) { b = false; Altersklassen aks = wk.getAks(); for (int x = 0; x <
         * aks.size(); x++) { for (int y = 0; y < 2; y++) { JResultTable result =
         * JResultTable.getResultTable( filteredwk, aks.getAk(x), y == 1); if
         * (result.getRowCount() > 0) { double points = result.getPunkte(0); if (points
         * > 0.005) { b = true; break; } } } if (b) { break; } } }
         */

        warning.setVisible(!filteredwk.isCompetitionComplete());
        filter.setVisible(filteredwk.isFilterActive());

        print.setEnabled(b);
        preview.setEnabled(b);
    }

    JSelectionDialog printDialog = null;
    JSelectionDialog previewDialog = null;
    private Consumer<boolean[][]> nachAuswahl = auswahl -> {
    };

    private void initDialogs() {
        if (printDialog == null) {
            @SuppressWarnings("rawtypes")
            AWettkampf wk = core.getFilteredWettkampf();
            printDialog = new JSelectionDialog(controller.getWindow(), wk,
                    auswahl -> nachAuswahl.accept(auswahl), I18n.get("Print"), JSelectionDialog.MODE_AK_SELECTION);
            previewDialog = new JSelectionDialog(controller.getWindow(), wk,
                    auswahl -> nachAuswahl.accept(auswahl), I18n.get("Preview"), JSelectionDialog.MODE_AK_SELECTION);
        }
    }

    @Override
    protected boolean[][] captureSelection() {
        return null;
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<boolean[][]> weiter) {
        nachAuswahl = weiter;
        initDialogs();
        JSelectionDialog dialog = ausgabe == Ausgabe.DRUCK ? printDialog : previewDialog;
        dialog.setCompetition(core.getFilteredWettkampf());
        dialog.setDiscipline(JSelectionDialog.ALL_DISCIPLINES);
        dialog.setMinPoints(0.005);
        dialog.setVisible(true);
    }

    @Override
    protected Printable create(boolean[][] selection) {
        return GraphUtils.getPrintable(core.getFilteredWettkampf(), selection, false);
    }
}
