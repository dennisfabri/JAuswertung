package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.function.Consumer;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.UpdateEventConstants;
import de.df.jauswertung.gui.penalties.PenaltyUtils;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;

public class PenaltylistePrinter extends APrinter<PenaltylistePrinter.Optionen> {

    private JSelectionDialog printDialog = null;
    private JSelectionDialog previewDialog = null;
    private Consumer<boolean[][]> nachAuswahl = auswahl -> {
    };

    @SuppressWarnings("rawtypes")
    private void initDialogs() {
        if (printDialog == null) {
            AWettkampf wk = core.getFilteredWettkampf();
            printDialog = new JSelectionDialog(controller.getWindow(), wk, auswahl -> nachAuswahl.accept(auswahl),
                    I18n.get("Print"), JSelectionDialog.MODE_AK_SELECTION);
            previewDialog = new JSelectionDialog(controller.getWindow(), wk, auswahl -> nachAuswahl.accept(auswahl),
                    I18n.get("Preview"), JSelectionDialog.MODE_AK_SELECTION);
        }
    }

    private CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;
    private JLabel warning;
    private JLabel filter;
    private JCheckBox kurz;

    private JComboBox<String> disziplin;

    public PenaltylistePrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Penaltylist"));
        core = plugin;
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout(
                "4dlu:grow,fill:default,4dlu,fill:default,4dlu,fill:default," + "4dlu,fill:default,4dlu,fill:default,"
                        + "4dlu,fill:default,4dlu",
                "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        print = createPrintButton();
        preview = createPreviewButton();

        disziplin = new JComboBox(new Object[] { I18n.get("All") });
        disziplin.setEnabled(false);

        warning = new JLabel(" ", IconManager.getSmallIcon("warn"), 0);
        warning.setToolTipText(I18n.get("InputNotComplete"));
        warning.setVisible(false);

        filter = new JLabel(IconManager.getSmallIcon("filter"));
        filter.setToolTipText(I18n.get("InputFiltered"));
        filter.setVisible(false);

        kurz = new JCheckBox(I18n.get("Shortform"));

        print.setEnabled(false);
        preview.setEnabled(false);

        panel.add(filter, CC.xy(2, 2));
        panel.add(warning, CC.xy(4, 2));
        panel.add(kurz, CC.xy(6, 2));
        panel.add(disziplin, CC.xy(8, 2));
        panel.add(preview, CC.xy(10, 2));
        panel.add(print, CC.xy(12, 2));
    }

    @SuppressWarnings({ "unchecked" })
    private void checkPenalties(@SuppressWarnings("rawtypes") AWettkampf wk) {
        boolean b = PenaltyUtils.hasPenalties(wk) && !wk.isHeatBased();
        print.setEnabled(b);
        preview.setEnabled(b);
        disziplin.setEnabled(b);
        kurz.setEnabled(b);
        warning.setVisible(b && !wk.isCompetitionComplete());
        filter.setVisible(b && core.getWettkampf().isFilterActive());
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Penaltylist");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        if ((due.getChangeReason() & UpdateEventConstants.REASON_AKS_CHANGED) > 0) {
            updateDisciplines();
        }
        if (core.getWettkampf().hasSchwimmer()) {
            checkPenalties(filteredwk);
        }
    }

    private void updateDisciplines() {
        int max = core.getWettkampf().getRegelwerk().getMaxDisciplineCount();

        if (max + 1 == disziplin.getItemCount()) {
            return;
        }

        int index = Math.min(max, Math.max(0, disziplin.getSelectedIndex()));
        if (index == disziplin.getItemCount() - 1) {
            index = max;
        }

        disziplin.removeAllItems();
        String[] daten = new String[max + 1];
        for (int x = 0; x < max; x++) {
            daten[x] = I18n.get("DisciplineNumber", x + 1);
        }
        daten[max] = I18n.get("All");
        disziplin.setModel(new DefaultComboBoxModel<>(daten));
        disziplin.setSelectedIndex(index);
    }

    static Printable getPrintable(CorePlugin core, int index, boolean[][] selected, boolean kurz) {
        return de.df.jauswertung.print.PrintableCreator.createPenaltiesPrintable(core.getFilteredWettkampf(), index,
                selected, kurz);
    }

    Printable getPrintable(boolean[][] selected, int index, boolean isKurz) {
        return PrintManager.getFinalPrintable(
                getPrintable(core, index, selected, isKurz),
                core.getLastChangedDate(), true,
                I18n.get("Penaltylist"));
    }

    record Optionen(boolean[][] auswahl, int disziplin, boolean kurz) {

        Optionen mitAuswahl(boolean[][] neueAuswahl) {
            return new Optionen(neueAuswahl, disziplin, kurz);
        }
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(null, disziplin.getSelectedIndex(), kurz.isSelected());
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        Optionen optionen = captureSelection();
        nachAuswahl = auswahl -> weiter.accept(optionen.mitAuswahl(auswahl));
        initDialogs();
        JSelectionDialog dialog = ausgabe == Ausgabe.DRUCK ? printDialog : previewDialog;
        int disz = optionen.disziplin();
        if (disz + 1 == disziplin.getItemCount()) {
            disz = JSelectionDialog.ALL_DISCIPLINES;
        }
        dialog.setCompetition(core.getFilteredWettkampf());
        dialog.setDiscipline(disz);
        dialog.setVisible(true);
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.auswahl(), selection.disziplin(), selection.kurz());
    }
}
