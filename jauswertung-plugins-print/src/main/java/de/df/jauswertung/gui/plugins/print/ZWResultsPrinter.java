package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.function.UnaryOperator;
import java.util.function.Consumer;
import java.util.List;

import javax.swing.*;
import javax.swing.JComponent;


import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.DataTableUtils;
import de.df.jutils.gui.jtable.ExtendedTableModel;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.EmptyPrintable;
import de.df.jutils.print.printables.JTablePrintable;

class ZWResultsPrinter extends APrinter<ZWResultsPrinter.Optionen> {

    private JLabel warning = null;
    private JLabel filter = null;
    private JUnterschriftAuswahl unterschrift = null;

    private JSelectionDialog printDialog = null;
    private JSelectionDialog previewDialog = null;
    private Consumer<boolean[][]> nachAuswahl = auswahl -> {
    };

    @SuppressWarnings("rawtypes")
    private void initDialogs() {
        if (printDialog == null) {
            AWettkampf wk = core.getFilteredWettkampf();
            printDialog = new JSelectionDialog(controller.getWindow(), wk,
                    auswahl -> nachAuswahl.accept(auswahl), I18n.get("Print"), JSelectionDialog.MODE_AK_SELECTION);
            previewDialog = new JSelectionDialog(controller.getWindow(), wk,
                    auswahl -> nachAuswahl.accept(auswahl), I18n.get("Preview"), JSelectionDialog.MODE_AK_SELECTION);
        }
    }

    public ZWResultsPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("ZWResults"));
        initGUI();
    }

    private void initGUI() {

        setAusgabeMoeglich(false);

        warning = new JLabel(IconManager.getSmallIcon("warn"));
        warning.setToolTipText(I18n.get("InputNotComplete"));
        warning.setVisible(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        unterschrift = new JUnterschriftAuswahl("ZWResultsSignature", "ZWResultsWithSignature");
    }


    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(filter, warning, unterschrift);
    }

    @Override
    public String getName() {
        return I18n.get("ZWResults");
    }

    @Override
    public <T extends ASchwimmer> void dataUpdated(UpdateEvent due, AWettkampf<T> wk, AWettkampf<T> filteredwk) {
        boolean result = false;
        if (filteredwk != null && filteredwk.hasSchwimmer()) {
            result = filteredwk.getSchwimmer().stream().anyMatch(t -> t.getAK().hasHLW());
        }

        setAusgabeMoeglich(result);
        unterschrift.setEnabled(result);
        checkWarning(filteredwk);
        filter.setVisible(result && wk.isFilterActive());
    }

    <T extends ASchwimmer> void checkWarning(AWettkampf<T> wk) {
        warning.setVisible(getPreviewButton().isEnabled() && !wk.isHlwComplete());
    }

    Printable getPrintable(boolean[][] selected, UnaryOperator<Printable> unterschrift) {
        AWettkampf<?> wk = core.getFilteredWettkampf();

        ExtendedTableModel[] etm = DataTableUtils.zusatzwertungResults(wk, selected, null, PrintUtils.printZWnames);
        if (etm == null) {
            return EmptyPrintable.Instance;
        }
        Printable p = PrintManager.getPrintable(etm, JTablePrintable.OPT_ALL, true, true);
        p = unterschrift.apply(p);
        return PrintManager.getFinalPrintable(p, wk.getLastChangedDate(), I18n.get("ZWResults"), I18n.get("ZWResults"));
    }

    record Optionen(boolean[][] auswahl, UnaryOperator<Printable> unterschrift) {

        Optionen mitAuswahl(boolean[][] neueAuswahl) {
            return new Optionen(neueAuswahl, unterschrift);
        }
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(null, unterschrift.getUnterschrift());
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        nachAuswahl = auswahl -> weiter.accept(captureSelection().mitAuswahl(auswahl));
        initDialogs();
        JSelectionDialog dialog = ausgabe == Ausgabe.DRUCK ? printDialog : previewDialog;
        dialog.setCompetition(core.getFilteredWettkampf());
        dialog.setDiscipline(ASchwimmer.DISCIPLINE_NUMBER_ZW);
        dialog.setVisible(true);
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.auswahl(), selection.unterschrift());
    }
}
