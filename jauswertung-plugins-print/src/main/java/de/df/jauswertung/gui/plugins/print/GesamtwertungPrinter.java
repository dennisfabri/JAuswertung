package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.Utils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class GesamtwertungPrinter extends APrinter<Boolean> {

    private static final String TITLE = "GroupEvaluation";
    
    private JComboBox<String> type = null;

    public GesamtwertungPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get(TITLE));
        initGUI();
    }

    private void initGUI() {

        setAusgabeMoeglich(false);
        type = new JComboBox<>(new String[] { I18n.get("Organization"), I18n.get("Qualifikationsebene") });
        type.setSelectedIndex(0);
        type.addActionListener(arg0 -> dataUpdated(null, core.getWettkampf(), core.getFilteredWettkampf()));
    }

    @Override
    protected Set<Symbol> getSymbole() {
        return EnumSet.allOf(Symbol.class);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return List.of(new JLabel(I18n.get("GroupBy")), type);
    }

    @Override
    public String getName() {
        return I18n.get(TITLE);
    }

    @Override
    public <T extends ASchwimmer> void dataUpdated(UpdateEvent due, AWettkampf<T> wk, AWettkampf<T> filteredwk) {
        boolean result = false;
        if (filteredwk.getRegelwerk().hasGesamtwertung() && filteredwk.hasSchwimmer()) {
            result = true;
        }
        boolean resultfilter = result;
        if (result && (type.getSelectedIndex() > 0)) {
            filteredwk = Utils.copy(filteredwk);
            LinkedList<T> ll = filteredwk.getSchwimmer();
            for (T s : ll) {
                if (s.getQualifikationsebene().length() == 0) {
                    filteredwk.removeSchwimmer(s);
                }
            }
            boolean resulttype = false;
            if (filteredwk.getRegelwerk().hasGesamtwertung() && filteredwk.hasSchwimmer()) {
                resulttype = true;
            }
            if (!resulttype) {
                type.setSelectedIndex(0);
            }
        }
        type.setEnabled(result);
        zeigeUnvollstaendig(resultfilter && !filteredwk.isCompetitionComplete());
        zeigeFilter(resultfilter && wk.isFilterActive());
        setAusgabeMoeglich(result);
    }

    Printable getPrintable(boolean byQualifikationsebene) {
        AWettkampf<ASchwimmer> wk = Utils.copy(core.getFilteredWettkampf());
        if (byQualifikationsebene) {
            LinkedList<ASchwimmer> ll = wk.getSchwimmer();
            for (ASchwimmer s : ll) {
                if (s.getQualifikationsebene().length() == 0) {
                    wk.removeSchwimmer(s);
                } else {
                    s.setGliederung(s.getQualifikationsebene());
                }
            }
        }
        return PrintManager.getFinalPrintable(PrintUtils.getGesamtwertungPrintable(wk), core.getLastChangedDate(), true,
                I18n.get(TITLE));
    }

    @Override
    protected Boolean captureSelection() {
        return type.getSelectedIndex() > 0;
    }

    @Override
    protected Printable create(Boolean selection) {
        return getPrintable(selection);
    }
}
