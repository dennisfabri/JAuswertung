package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.gui.UpdateEventConstants.REASON_AKS_CHANGED;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_FILTER_SELECTION;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_NEW_TN;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_NEW_WK;
import static de.df.jauswertung.gui.UpdateEventConstants.REASON_POINTS_CHANGED;

import java.awt.print.Printable;
import java.util.LinkedList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTable.PrintMode;


import de.df.jauswertung.util.TimelimitUtils;
import de.df.jauswertung.util.DataTableUtils;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.Timelimits;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.print.PrintUtils;
import de.df.jutils.gui.jtable.JTableUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.JTablePrintable;
import javax.swing.table.TableModel;
import javax.swing.JComponent;

class BrokenLimitsPrinter extends APrinter<Integer> {

    private JLabel filter;
    private JLabel warning;
    private JComboBox<String> agegroup;

    public BrokenLimitsPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("Timelimits"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        warning = new JLabel(IconManager.getSmallIcon("warn"));
        warning.setToolTipText(I18n.get("InputNotComplete"));
        warning.setVisible(false);

        agegroup = new JComboBox<>();
        agegroup.addActionListener(e -> {
            if (isUpdating) {
                return;
            }
            checkWarning(core.getFilteredWettkampf());
        });

    }

    private boolean isUpdating = false;
    private boolean hasResults = false;

    void checkMeldungen(@SuppressWarnings("rawtypes") AWettkampf wk, long reason) {
        try {
            isUpdating = true;

            boolean result = hasResults;
            if ((wk != null) && (wk.hasSchwimmer())) {
                if ((reason & (REASON_AKS_CHANGED | REASON_NEW_TN | REASON_FILTER_SELECTION | REASON_POINTS_CHANGED
                        | REASON_FILTERS_CHANGED | REASON_LOAD_WK
                        | REASON_NEW_WK)) > 0) {
                    result = false;
                    int index = Math.max(0, agegroup.getSelectedIndex());
                    List<String> names = new LinkedList<>();
                    agegroup.removeAllItems();
                    Regelwerk aks = wk.getRegelwerk();
                    for (int x = 0; x < aks.size(); x++) {
                        result = true;
                        names.addLast(aks.getAk(x).getName());
                    }
                    names.addLast(I18n.get("All"));
                    agegroup.setModel(new DefaultComboBoxModel<>(names.toArray(new String[names.size()])));
                    if (names.isEmpty()) {
                        agegroup.addItem(I18n.get("Empty"));
                    }
                    if (agegroup.getSelectedIndex() < 0) {
                        index = agegroup.getItemCount() - 1;
                    }
                    if (agegroup.getItemCount() <= index) {
                        index = agegroup.getItemCount() - 1;
                    }
                    agegroup.setSelectedIndex(index);
                }
            } else {
                result = false;
                agegroup.removeAllItems();
            }
            hasResults = result;

            agegroup.setEnabled(result && (agegroup.getItemCount() > 1));
            filter.setVisible(result && (wk != null) && wk.isFilterActive());
            checkWarning(wk);
        } catch (RuntimeException e) {
            e.printStackTrace();
        } finally {
            isUpdating = false;
        }
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(filter, warning, agegroup);
    }

    @Override
    public String getName() {
        return I18n.get("Timelimits");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkMeldungen(filteredwk, due.getChangeReason());
    }

    Printable getPrintable(int index) {
        Printable p = getPrintable(core.getFilteredWettkampf(), index);
        return PrintManager.getFinalPrintable(p, core.getLastChangedDate(), getName(), getName());

    }

    static boolean checkRecords(AWettkampf<ASchwimmer> wk, int index) {
        return TimelimitUtils.hasBrokenTimelimits(wk, index);
    }

    JTable getData(AWettkampf<ASchwimmer> wk, int index) {
        TableModel tm = DataTableUtils.brokenTimelimits(wk, index);
        return EDTUtils.executeOnEDTwithReturn(() -> {
            JTable table = new JTable(tm);
            if (PrintUtils.printOmitOrganisationForTeams && (((AWettkampf) wk) instanceof MannschaftWettkampf)) {
                JTableUtils.hideColumnAndRemoveData(table, 1);
            }
            return table;
        });
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    Printable getPrintable(AWettkampf wk, int index) {
        JTable table = getData(wk, index);
        return EDTUtils.executeOnEDTwithReturn(() -> new JTablePrintable(table, JTablePrintable.OPT_ALL, true,
                PrintMode.FIT_WIDTH, true, PrintManager.getFont()));
    }

    @SuppressWarnings("rawtypes")
    void checkWarning(AWettkampf wk) {
        boolean check = true;
        int index = agegroup.getSelectedIndex();
        if ((index < wk.getRegelwerk().size()) && (index >= 0)) {
            check = !wk.isAgegroupComplete(index);
        } else {
            check = !wk.isCompetitionComplete();
        }
        warning.setVisible(check);

        @SuppressWarnings("unchecked")
        boolean b = checkRecords(wk, index);
        setAusgabeMoeglich(b);
    }

    @Override
    protected Integer captureSelection() {
        return agegroup.getSelectedIndex();
    }

    @Override
    protected Printable create(Integer selection) {
        return getPrintable(selection);
    }
}
