package de.df.jauswertung.gui.plugins.print;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.util.DataTableUtils;
import de.df.jauswertung.util.ResultUtils;
import de.df.jauswertung.util.SearchUtils;
import de.df.jauswertung.util.SelectionConstructor;
import de.df.jauswertung.util.vergleicher.SchwimmerGliederungVergleicher;
import de.df.jauswertung.util.vergleicher.SchwimmerMeldepunkteVergleicher;
import de.df.jutils.gui.jtable.ExtendedTableModel;
import de.df.jutils.gui.jtable.JTableUtils;
import de.df.jutils.gui.window.JSelectionDialog;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.JTablePrintable;

import javax.swing.*;
import java.awt.print.Printable;
import java.util.LinkedList;
import java.util.function.Consumer;

class WeitermeldungPrinter extends APrinter<WeitermeldungPrinter.Optionen> {

    static final DataTableUtils.RegistrationDetails DETAILS = DataTableUtils.RegistrationDetails.WITHOUT_IMPORT_ID;

    private final CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;
    private JLabel filter;
    private JCheckBox alltimes;

    private JSelectionDialog einzel = null;
    private JSelectionDialog mannschaft = null;
    private JSelectionDialog selection = null;

    public WeitermeldungPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Weitermeldung"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        print = createPrintButton();
        print.setEnabled(false);

        preview = createPreviewButton();
        preview.setEnabled(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        alltimes = new JCheckBox(I18n.get("PrintAllTimes"));
        alltimes.setToolTipText(I18n.getToolTip("PrintAllTimes"));
        alltimes.setSelected(true);
        alltimes.setEnabled(false);

        FormLayout layout = new FormLayout("4dlu:grow,fill:default," + "4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu", "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        panel.add(filter, CC.xy(2, 2));
        panel.add(alltimes, CC.xy(4, 2));
        panel.add(preview, CC.xy(6, 2));
        panel.add(print, CC.xy(8, 2));
    }

    @SuppressWarnings("rawtypes")
    void checkMeldungen(AWettkampf wk, AWettkampf filteredwk) {
        boolean b = filteredwk.hasSchwimmer() && !wk.isHeatBased();
        alltimes.setEnabled(b);
        print.setEnabled(b);
        preview.setEnabled(b);
        filter.setVisible(b && wk.isFilterActive());
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Weitermeldung");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkMeldungen(wk, filteredwk);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ExtendedTableModel[] getTableModels(boolean[] selected, boolean allTimes) {
        AWettkampf wk = ResultUtils.convertResultsToMeldung(core.getFilteredWettkampf(), allTimes);
        if (!wk.hasSchwimmer()) {
            return null;
        }
        LinkedList<ExtendedTableModel> result = new LinkedList<>();

        Regelwerk aks = wk.getRegelwerk();
        for (int x = 0; x < aks.size(); x++) {
            for (int y = 0; y < 2; y++) {
                LinkedList<ASchwimmer> schwimmer = SearchUtils.getSchwimmer(wk, aks.getAk(x), y == 1);
                if ((schwimmer != null) && !schwimmer.isEmpty()) {
                    schwimmer.sort(new SchwimmerGliederungVergleicher());
                    schwimmer.sort(new SchwimmerMeldepunkteVergleicher());
                    ExtendedTableModel etm = DataTableUtils.registration(wk, schwimmer, DETAILS, selected, false, null);
                    etm.setName(aks.getAk(x).getName() + " " + I18n.geschlechtToString(aks, y == 1));
                    result.addLast(etm);
                }
            }
        }
        return result.toArray(new ExtendedTableModel[0]);
    }

    private JTable[] getTables(boolean[] selected, boolean allTimes) {
        ExtendedTableModel[] etm = getTableModels(selected, allTimes);
        JTable[] tables = new JTable[etm.length];
        for (int x = 0; x < etm.length; x++) {
            JTable table = new JTable(etm[x]);
            JTableUtils.setAlignmentRenderer(table, etm[x].getColumnAlignments(), SwingConstants.LEFT);
            table.setName(etm[x].getName());
            tables[x] = table;
        }
        return tables;
    }


    Printable getPrintable(boolean[] selected, boolean allTimes) {
        JTable[] tables = getTables(selected, allTimes);
        String[] names = new String[tables.length];
        for (int x = 0; x < tables.length; x++) {
            names[x] = I18n.get("Registration") + " - " + tables[x].getName();
        }
        Printable p = PrintManager.getPrintable(tables, names, JTablePrintable.OPT_ALL, true, true);
        return PrintManager.getFinalPrintable(p, core.getLastChangedDate(), (String) null, I18n.get("Registration"));
    }

    @SuppressWarnings("rawtypes")
    private void checkDialog() {
        if (((AWettkampf) core.getWettkampf()) instanceof EinzelWettkampf) {
            if (einzel == null) {
                SelectionConstructor sc = columnSelection(true);
                einzel = new JSelectionDialog(controller.getWindow(),
                                              I18n.get("Weitermeldung"),
                                              sc.getTexts(),
                                              sc.getValues(),
                                              false,
                                              IconManager.getIconBundle());
            }
            selection = einzel;
        } else {
            if (mannschaft == null) {
                SelectionConstructor sc = columnSelection(false);
                mannschaft = new JSelectionDialog(controller.getWindow(), I18n.get("Weitermeldung"), sc.getTexts(),
                                                  sc.getValues(), false,
                                                  IconManager.getIconBundle());
            }
            selection = mannschaft;
        }
    }

    static SelectionConstructor columnSelection(boolean einzel) {
        SelectionConstructor sc = new SelectionConstructor();
        sc.add(I18n.get("Startnumber"), false);
        if (einzel) {
            sc.add(I18n.get("FamilyName"), true);
            sc.add(I18n.get("FirstName"), true);
            sc.add(I18n.get("YearOfBirth"), true);
        } else {
            sc.add(I18n.get("Name"), true);
        }
        sc.add(I18n.get("Organisation"), true);
        sc.add(I18n.get("Qualifikationsebene"), true);
        sc.add(I18n.get("AgeGroup"), false);
        sc.add(I18n.get("Sex"), false);
        sc.add(I18n.get("ReportedRank"), false);
        sc.add(I18n.get("ReportedPoints"), false);
        sc.add(I18n.get("Protocol"), false);
        sc.add(I18n.get("AusserKonkurrenz"), false);
        sc.add(I18n.get("Comment"), false);
        sc.add(I18n.get("Startunterlagenkontrolle"), false);
        sc.add(I18n.get("Qualification"), true);
        return sc;
    }

    record Optionen(boolean[] spalten, boolean alleZeiten) {
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(null, alltimes.isSelected());
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        boolean alleZeiten = captureSelection().alleZeiten();
        checkDialog();
        selection.setVisible(true);
        if (selection.isAccepted()) {
            weiter.accept(new Optionen(selection.getSelection(), alleZeiten));
        }
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.spalten(), selection.alleZeiten());
    }
}
