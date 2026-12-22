package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.LinkedList;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.PrintUtils;
import de.df.jutils.plugin.IPluginManager;

class ResultsPerDisciplinePrinter extends APerDisciplinePrinter {

    public ResultsPerDisciplinePrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, true);
    }

    @Override
    public String getName() {
        return I18n.get("Einzelwertung");
    }

    @Override
    @SuppressWarnings("unchecked")
    protected LinkedList<Printable> getPrintable(boolean[][] selected, AWettkampf wk, int qualification) {
        return PrintUtils.getFullResultsPrintable(selected, wk, true, PrintUtils.printPointsInDisciplineResults,
                qualification);
    }

    @Override
    protected boolean bietetExport() {
        return true;
    }

    @Override
    protected boolean hasExport(AWettkampf<?> wk) {
        return wk.isHeatBased();
    }
}
