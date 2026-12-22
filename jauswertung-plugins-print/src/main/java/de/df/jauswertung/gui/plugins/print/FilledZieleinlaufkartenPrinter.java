package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.ZieleinlaufkartenPrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.print.PageMode;

class FilledZieleinlaufkartenPrinter extends AFilledKartenPrinter {

    public FilledZieleinlaufkartenPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Zieleinlaufkarten"), false);
    }

    @Override
    public String getName() {
        return I18n.get("FilledZieleinlaufkarten");
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Override
    protected Printable getPrintable(AWettkampf[] wk, PageMode mode, boolean printEmptyCards, boolean allheats,
            int minheat, int maxheat, int bahn) {
        return new ZieleinlaufkartenPrintable(wk, mode, allheats, minheat, maxheat);
    }
}