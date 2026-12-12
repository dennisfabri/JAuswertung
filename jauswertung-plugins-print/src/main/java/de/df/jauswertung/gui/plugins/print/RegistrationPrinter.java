package de.df.jauswertung.gui.plugins.print;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jauswertung.util.DataTableUtils;
import de.df.jauswertung.util.SelectionConstructor;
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

class RegistrationPrinter extends APrinter<RegistrationPrinter.Optionen> {

    static final DataTableUtils.RegistrationDetails DETAILS = DataTableUtils.RegistrationDetails.SHORT;

    private final CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;
    private JLabel filter;
    private JComboBox<String> order;

    private JSelectionDialog einzel = null;
    private JSelectionDialog mannschaft = null;
    private JSelectionDialog selection = null;

    public RegistrationPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Registrations"));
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

        order = new JComboBox<>(new String[]{I18n.get("Startnumber"), I18n.get("Organisation"),
                I18n.get("AgeGroup"), I18n.get("Name")});
        order.setSelectedIndex(2);

        FormLayout layout = new FormLayout(
                "0dlu,fill:default,4dlu:grow,fill:default,"
                        + "4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        panel.add(filter, CC.xy(4, 2));
        panel.add(new JLabel(I18n.get("SortBy")), CC.xy(6, 2));
        panel.add(order, CC.xy(8, 2));
        panel.add(preview, CC.xy(10, 2));
        panel.add(print, CC.xy(12, 2));
    }

    @SuppressWarnings("rawtypes")
    void checkMeldungen(AWettkampf wk) {
        boolean b = wk.hasSchwimmer();
        print.setEnabled(b);
        preview.setEnabled(b);
        filter.setVisible(b && core.getWettkampf().isFilterActive());
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Registrations");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        order.setEnabled(filteredwk.hasSchwimmer());
        checkMeldungen(filteredwk);
    }

    @SuppressWarnings({"unchecked"})
    private <T extends ASchwimmer> ExtendedTableModel getTableModel(boolean[] selected, int sortOrder) {
        AWettkampf<T> wk = core.getFilteredWettkampf();
        LinkedList<T> schwimmer = wk.getSchwimmer();
        switch (sortOrder) {
            case 1:
                schwimmer.sort(CompetitionUtils.VERGLEICHER_MELDEPUNKTE);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_NAME);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_ALTERSKLASSE);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_GLIEDERUNG);
                break;
            case 2:
                schwimmer.sort(CompetitionUtils.VERGLEICHER_NAME);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_GLIEDERUNG);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_MELDEPUNKTE);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_ALTERSKLASSE);
                break;
            case 3:
                schwimmer.sort(CompetitionUtils.VERGLEICHER_GLIEDERUNG);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_MELDEPUNKTE);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_ALTERSKLASSE);
                schwimmer.sort(CompetitionUtils.VERGLEICHER_NAME);
                break;
            default:
                schwimmer.sort(CompetitionUtils.VERGLEICHER_STARTNUMMER);
                break;
        }
        return DataTableUtils.registration(wk, schwimmer, DETAILS, selected, false,
                                           null);
    }

    private JTable getTable(boolean[] selected, int sortOrder) {
        ExtendedTableModel etm = getTableModel(selected, sortOrder);
        JTable table = new JTable(etm);
        JTableUtils.setAlignmentRenderer(table, etm.getColumnAlignments(), SwingConstants.LEFT);
        return table;
    }

    Printable getPrintable(boolean[] selected, int sortOrder) {
        Printable p = PrintManager.getPrintable(getTable(selected, sortOrder), null, JTablePrintable.OPT_ALL, true, true);
        return PrintManager.getFinalPrintable(p, core.getLastChangedDate(), I18n.get("Registrations"),
                                              I18n.get("Registrations"));
    }

    @SuppressWarnings("rawtypes")
    private void checkDialog() {
        if (((AWettkampf) core.getWettkampf()) instanceof EinzelWettkampf) {
            if (einzel == null) {
                SelectionConstructor sc = columnSelection(true);
                einzel = new JSelectionDialog(controller.getWindow(), I18n.get("Registrations"), sc.getTexts(),
                                              sc.getValues(), false,
                                              IconManager.getIconBundle());
            }
            selection = einzel;
        } else {
            if (mannschaft == null) {
                SelectionConstructor sc = columnSelection(false);
                mannschaft = new JSelectionDialog(controller.getWindow(), I18n.get("Registrations"), sc.getTexts(),
                                                  sc.getValues(), false,
                                                  IconManager.getIconBundle());
            }
            selection = mannschaft;
        }
    }

    static SelectionConstructor columnSelection(boolean einzel) {
        SelectionConstructor sc = new SelectionConstructor();
        sc.add(I18n.get("Startnumber"), true);
        if (einzel) {
            sc.add(I18n.get("FamilyName"), true);
            sc.add(I18n.get("FirstName"), true);
            sc.add(I18n.get("YearOfBirth"), true);
        } else {
            sc.add(I18n.get("Name"), true);
        }
        sc.add(I18n.get("Organisation"), true);
        sc.add(I18n.get("Qualifikationsebene"), false);
        sc.add(I18n.get("AgeGroup"), true);
        sc.add(I18n.get("Sex"), true);
        sc.add(I18n.get("ReportedRank"), false);
        sc.add(I18n.get("ReportedPoints"), true);
        sc.add(I18n.get("Protocol"), false);
        sc.add(I18n.get("AusserKonkurrenz"), false);
        sc.add(I18n.get("Comment"), false);
        sc.add(I18n.get("Startunterlagenkontrolle"), false);
        sc.add(I18n.get("Qualification"), false);
        return sc;
    }

    record Optionen(boolean[] spalten, int sortierung) {
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(null, order.getSelectedIndex());
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        Optionen optionen = captureSelection();
        checkDialog();
        selection.setVisible(true);
        if (selection.isAccepted()) {
            weiter.accept(new Optionen(selection.getSelection(), optionen.sortierung()));
        }
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.spalten(), selection.sortierung());
    }
}
