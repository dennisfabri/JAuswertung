package de.df.jauswertung.gui.plugins.print;

import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.doping.DopingSelection;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;

class DopinglistenPrinter extends ASelectionlistPrinter {

    public DopinglistenPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Dopingkontrolle"), new DopingSelection());
    }
}