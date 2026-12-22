package de.df.jauswertung.gui.plugins.print;

import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.startpass.StartpassSelection;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;

class StartpassPrinter extends ASelectionlistPrinter {

    public StartpassPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, I18n.get("Startunterlagenkontrolle"), new StartpassSelection());
    }
}