package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LAUF_LIST_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_NEW_WK;

import java.awt.print.Printable;

import javax.swing.JTable;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.gui.util.TableHeatUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class LaufeinteilungKompaktPrinter extends APrinter<Void> {

    public LaufeinteilungKompaktPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("HeatarrangementCompact"));
        initGUI();
    }

    private void initGUI() {
        setAusgabeMoeglich(false);

    }

    void checkLaufliste() {
        AWettkampf<?> wk = core.getWettkampf();
        boolean b = wk.hasSchwimmer() && wk.hasLaufliste() && !wk.isHeatBased();
        if (b) {
            b = TableHeatUtils.checkLaufeinteilungKompaktTabellen(wk);
        }
        setAusgabeMoeglich(b);
    }

    @Override
    public String getName() {
        return I18n.get("HeatarrangementCompact");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        if (due.isReason(REASON_LAUF_LIST_CHANGED | REASON_FILTERS_CHANGED | REASON_LOAD_WK | REASON_NEW_WK)) {
            checkLaufliste();            
        }
    }

    Printable getPrintable() {
        try {
            JTable[] tables = TableHeatUtils.getLaufeinteilungKompaktTabellen(core.getWettkampf());
            Printable internal = LaufTabellenPrintable.aus(tables);
            return PrintManager.getFinalPrintable(internal, core.getLastChangedDate(), I18n.get("Heatarrangement"),
                    I18n.get("Heatarrangement"));
        } catch (Exception t) {
            log.error("Could not create compact heat arrangement", t);
        }
        return null;
    }

    @Override
    protected Void captureSelection() {
        return null;
    }

    @Override
    protected Printable create(Void selection) {
        return getPrintable();
    }
}
