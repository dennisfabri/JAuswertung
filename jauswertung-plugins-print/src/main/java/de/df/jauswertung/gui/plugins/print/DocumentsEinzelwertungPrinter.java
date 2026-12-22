package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.LinkedList;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.util.GraphUtils;
import de.df.jutils.plugin.IPluginManager;

class DocumentsEinzelwertungPrinter extends APerDisciplinePrinter {

    public DocumentsEinzelwertungPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, false);
    }

    @Override
    public String getName() {
        return I18n.get("DocumentsEinzelwertung");
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Override
    protected LinkedList<Printable> getPrintable(boolean[][] selected, AWettkampf wk, int qualification) {
        LinkedList<Printable> ll = new LinkedList<>();
        Printable p = GraphUtils.getPrintable(wk, selected, true);
        if (p != null) {
            ll.add(p);
        }
        return ll;
    }

    @Override
    protected boolean isPrintable(AWettkampf<?> wk) {
        return GraphUtils.hasDocuments(wk, true);
    }
}