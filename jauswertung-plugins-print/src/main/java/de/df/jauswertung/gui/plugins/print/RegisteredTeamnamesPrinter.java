package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;

import de.df.jauswertung.core.events.UpdateEventConstants;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Mannschaft;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.TeamnamesRegistrationPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class RegisteredTeamnamesPrinter extends APrinter<String> {

    private JComboBox<String> organisation;
    private DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

    public RegisteredTeamnamesPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("RegisteredTeamnames"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);
        // order = new JComboBox(new String[] { I18n.get("Startnumber"),
        // I18n.get("Organisation"), I18n.get("AgeGroup"),
        // I18n.get("Name") });
        // order.setSelectedIndex(2);
        organisation = new JComboBox<>(model);
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.of(Symbol.FILTER);
    }

    @SuppressWarnings("rawtypes")
    void checkMeldungen(AWettkampf wk) {
        boolean b = wk instanceof MannschaftWettkampf && wk.hasSchwimmer();
        if (b) {
            boolean found = false;
            MannschaftWettkampf mwk = (MannschaftWettkampf) wk;
            for (Mannschaft m : mwk.getSchwimmer()) {
                if (m.hasMannschaftsmitglieder()) {
                    found = true;
                    break;
                }
            }
            b = found;
        }
        setAusgabeMoeglich(b);
        zeigeFilter(b && core.getWettkampf().isFilterActive());
        organisation.setEnabled(b);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(new JLabel(I18n.get("Organisation")), organisation);
    }

    @Override
    public String getName() {
        return I18n.get("RegisteredTeamnames");
    }

    @SuppressWarnings("rawtypes")
    @Override
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkMeldungen(filteredwk);

        if (filteredwk instanceof MannschaftWettkampf) {
            if (due.isReason(UpdateEventConstants.REASON_GLIEDERUNG_CHANGED
                    | UpdateEventConstants.REASON_FILTER_SELECTION | UpdateEventConstants.REASON_FILTERS_CHANGED
                    | UpdateEventConstants.REASON_LOAD_WK | UpdateEventConstants.REASON_NEW_TN
                    | UpdateEventConstants.REASON_NEW_WK | UpdateEventConstants.REASON_SWIMMER_CHANGED)) {
                MannschaftWettkampf mwk = (MannschaftWettkampf) wk;
                Object selected = model.getSelectedItem();
                model.removeAllElements();
                for (String s : mwk.getGliederungenMitQGliederung()) {
                    model.addElement(s);
                }
                model.addElement(I18n.get("All"));
                model.setSelectedItem(selected != null && model.getIndexOf(selected) >= 0 ? selected : I18n.get("All"));
            }
        } else {
            model.removeAllElements();
        }

    }

    private String getSelectedGliederung() {
        return organisation.getSelectedIndex() + 1 == model.getSize() ? null
                : organisation.getSelectedItem().toString();
    }

    Printable getPrintable(String gliederung) {
        MannschaftWettkampf wk = (MannschaftWettkampf) (AWettkampf<?>) core.getFilteredWettkampf();
        return new TeamnamesRegistrationPrintable(wk, gliederung);
    }

    @Override
    protected String captureSelection() {
        return getSelectedGliederung();
    }

    @Override
    protected Printable create(String selection) {
        return getPrintable(selection);
    }
}
