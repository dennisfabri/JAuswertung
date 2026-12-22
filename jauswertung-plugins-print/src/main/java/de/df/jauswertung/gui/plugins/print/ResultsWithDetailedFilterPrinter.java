package de.df.jauswertung.gui.plugins.print;

import java.awt.event.ItemEvent;
import java.awt.print.Printable;
import java.util.EnumSet;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.swing.JComponent;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.regelwerk.Wertungsgruppe;
import de.df.jauswertung.daten.regelwerk.WertungsgruppeException;
import de.df.jauswertung.gui.plugins.editor.WarningPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.core.AgegroupResultSelection;
import de.df.jauswertung.gui.plugins.core.IWettkampfProvider;
import de.df.jauswertung.gui.plugins.core.JResultsSelectionButton;
import de.df.jauswertung.gui.plugins.core.ResultSelectionUtils;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.gui.util.WertungsgruppenPruefung;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.SearchUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.printables.MultiplePrintable;

class ResultsWithDetailedFilterPrinter extends APrinter<ResultsWithDetailedFilterPrinter.Optionen> {

    WarningPlugin warn = null;

    private JResultsSelectionButton diszipline = null;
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

    public ResultsWithDetailedFilterPrinter(IPluginManager window, SessionPlugin plugin, WarningPlugin warn) {
        super(window, plugin, I18n.get("Results"));
        this.warn = warn;
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);
        diszipline = new JResultsSelectionButton(new IWettkampfProvider() {

            @Override
            public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
                return getAuswahlWettkampf();
            }
            
        });
        diszipline.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.DESELECTED) {
                checkWarning(wettkampfFuerFreigabe(core.getFilteredWettkampf()));
            }
        });

        unterschrift = new JUnterschriftAuswahl("ResultsSignature", "ResultsWithSignature");
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.allOf(Symbol.class);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(unterschrift, diszipline);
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
        setAusgabeMoeglich(result);
        unterschrift.setEnabled(result);
        if (result) {
            checkWarning(wettkampfFuerFreigabe(filteredwk));
        } else {
            zeigeUnvollstaendig(false);
            diszipline.setFreigabeUnvollstaendig(false);
        }
        zeigeFilter(result && wk.isFilterActive());
    }

    @SuppressWarnings("rawtypes")
    /**
     * The release button numbers age groups like the result competition, which only differs by the age groups that
     * scoring groups with a multi-event ranking add; copying is only needed for those.
     */
    private AWettkampf<?> wettkampfFuerFreigabe(AWettkampf<?> filteredwk) {
        boolean zusaetzlicheAltersklassen = Stream.of(filteredwk.getRegelwerk().getWertungsgruppen())
                .anyMatch(Wertungsgruppe::isProtokollMitMehrkampfwertung);
        return zusaetzlicheAltersklassen ? getAuswahlWettkampf() : filteredwk;
    }

    void checkWarning(AWettkampf<?> wk) {
        AgegroupResultSelection[] auswahl = diszipline.getSelection(wk);
        zeigeUnvollstaendig(
                getPreviewButton().isEnabled() && !ResultSelectionUtils.IsSelectedInputComplete(wk, auswahl));
        diszipline.setFreigabeUnvollstaendig(!ResultSelectionUtils.IsCompleteSelection(wk, auswahl));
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
