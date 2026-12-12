package de.df.jauswertung.gui.plugins.print;

import java.awt.event.ItemEvent;
import java.awt.print.Printable;
import java.util.function.UnaryOperator;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.regelwerk.WertungsgruppeException;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.plugins.WarningPlugin;
import de.df.jauswertung.gui.plugins.core.AgegroupResultSelection;
import de.df.jauswertung.gui.plugins.core.IWettkampfProvider;
import de.df.jauswertung.gui.plugins.core.JResultsSelectionButton;
import de.df.jauswertung.gui.plugins.core.ResultSelectionUtils;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.WertungsgruppenPruefung;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.SearchUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.MultiplePrintable;

class ResultsWithDetailedFilterPrinter extends APrinter<ResultsWithDetailedFilterPrinter.Optionen> {

    CorePlugin core = null;
    WarningPlugin warn = null;

    private JPanel panel = null;
    private JButton print = null;
    private JButton preview = null;
    private JResultsSelectionButton diszipline = null;
    private JLabel warning = null;
    private JLabel filter = null;
    private JUnterschriftAuswahl unterschrift = null;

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

    public ResultsWithDetailedFilterPrinter(IPluginManager window, CorePlugin plugin, WarningPlugin warn) {
        super(window, I18n.get("Results"));
        core = plugin;
        this.warn = warn;
        initGUI();
    }

    private void initGUI() {
        panel = new JPanel(
                new FormLayout(
                        "4dlu:grow,fill:default,4dlu,fill:default,4dlu,fill:default,"
                                + "4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                        "4dlu,fill:default,4dlu"));

        print = createPrintButton();
        print.setEnabled(false);

        preview = createPreviewButton();
        preview.setEnabled(false);

        warning = new JLabel(IconManager.getSmallIcon("warn"));
        warning.setToolTipText(I18n.get("InputNotCompleteOrSelected"));
        warning.setVisible(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        diszipline = new JResultsSelectionButton(new IWettkampfProvider() {

            @Override
            public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
                return getAuswahlWettkampf();
            }
            
        });
        diszipline.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.DESELECTED) {
                checkWarning(getAuswahlWettkampf());
            }
        });

        unterschrift = new JUnterschriftAuswahl("ResultsSignature", "ResultsWithSignature");

        panel.add(filter, CC.xy(2, 2));
        panel.add(warning, CC.xy(4, 2));
        panel.add(unterschrift, CC.xy(6, 2));
        panel.add(diszipline, CC.xy(8, 2));
        panel.add(preview, CC.xy(10, 2));
        panel.add(print, CC.xy(12, 2));
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("ResultsWithDetailedFilter");
    }

    @Override
    public <T extends ASchwimmer> void dataUpdated(UpdateEvent due, AWettkampf<T> wk, AWettkampf<T> filteredwk) {
        boolean result = false;
        if (wk.isHeatBased()) {
            result = false;
        } else {
            if (filteredwk == null) {
                filteredwk = wk;
            } else {
                if (filteredwk.hasSchwimmer()) {
                    result = true;
                }
            }
        }

        diszipline.setEnabled(result);
        print.setEnabled(result);
        preview.setEnabled(result);
        unterschrift.setEnabled(result);
        checkWarning(filteredwk);
        filter.setVisible(result && wk.isFilterActive());
    }

    @SuppressWarnings("rawtypes")
    void checkWarning(AWettkampf wk) {
        @SuppressWarnings("unchecked")
        boolean check = !ResultSelectionUtils.IsCompleteSelection(wk, diszipline.getSelection(wk));
        warning.setVisible(preview.isEnabled() && check);
    }

    /**
     * The selection keeps working when a scoring group cannot be merged; printing reports it.
     */
    <T extends ASchwimmer> AWettkampf<T> getAuswahlWettkampf() {
        try {
            return ResultSelectionUtils.getResultWettkampf(core.getFilteredWettkampf());
        } catch (WertungsgruppeException e) {
            return core.getFilteredWettkampf();
        }
    }

    private <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
        AWettkampf<T> wk = ResultSelectionUtils.getResultWettkampf(core.getFilteredWettkampf());
        return ResultSelectionUtils.getResultWettkampf(wk, diszipline.getSelection(wk));
    }

    <T extends ASchwimmer> Printable getPrintable(boolean[][] selected, AWettkampf<T> base,
            AgegroupResultSelection[] selection, UnaryOperator<Printable> unterschrift) {
        AWettkampf<T> wk = ResultSelectionUtils.getResultWettkampf(base, selection);

        List<T> remove = new LinkedList<>();
        for (int x = 0; x < selected.length; x++) {
            for (int y = 0; y < selected[x].length; y++) {
                if (!selected[x][y]) {
                    remove.addAll(SearchUtils.getSchwimmer(wk, wk.getRegelwerk().getAk(y), x == 1));
                }
            }
        }
        wk.removeSchwimmer(remove);

        boolean complete = ResultSelectionUtils.IsCompleteSelection(wk, selection) && wk.isCompetitionComplete();
        List<Printable> ps = null;
        if (complete) {
            ps = PrintUtils.getFullResultsPrintable(selected, wk, true, true, 0);
        } else {
            ps = PrintUtils.getIntermediateResults(selected, wk, wk.getRegelwerk().getMaxDisciplineCount(), true, true,
                    0);
        }
        Printable p = null;
        if (ps.size() == 1) {
            p = ps.getFirst();
        } else {
            p = new MultiplePrintable(ps);
        }
        p = unterschrift.apply(p);
        return PrintManager.getFinalPrintable(p, wk.getLastChangedDate(), true, I18n.get("Results"));
    }

    private void showSelectionDialog(JSelectionDialog dialog) {
        if (!ZielrichterentscheidPrinter.checkWettkampf(controller.getWindow(), core.getWettkampf())) {
            return;
        }
        if (!WertungsgruppenPruefung.pruefe(controller.getWindow(), core.getFilteredWettkampf())) {
            return;
        }

        @SuppressWarnings("rawtypes")
        AWettkampf wk = getWettkampf();
        dialog.setCompetition(wk);
        dialog.setDiscipline(JSelectionDialog.ALL_DISCIPLINES);
        dialog.setVisible(true);
    }

    record Optionen(boolean[][] auswahl, AWettkampf<ASchwimmer> basis, AgegroupResultSelection[] disziplinen,
            UnaryOperator<Printable> unterschrift) {

        Optionen mitAuswahl(boolean[][] neueAuswahl) {
            return new Optionen(neueAuswahl, basis, disziplinen, unterschrift);
        }
    }

    private Optionen optionen(AWettkampf<ASchwimmer> basis) {
        return new Optionen(null, basis, diszipline.getSelection(basis), unterschrift.getUnterschrift());
    }

    @Override
    protected Optionen captureSelection() {
        return optionen(ResultSelectionUtils.getResultWettkampf(core.getFilteredWettkampf()));
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        nachAuswahl = auswahl -> weiter.accept(captureSelection().mitAuswahl(auswahl));
        initDialogs();
        showSelectionDialog(ausgabe == Ausgabe.DRUCK ? printDialog : previewDialog);
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.auswahl(), selection.basis(), selection.disziplinen(), selection.unterschrift());
    }
}
