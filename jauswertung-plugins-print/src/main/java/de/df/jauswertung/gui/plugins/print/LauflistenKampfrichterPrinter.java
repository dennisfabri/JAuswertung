package de.df.jauswertung.gui.plugins.print;

import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;

class LauflistenKampfrichterPrinter extends ALauflistenPrinter {

    public LauflistenKampfrichterPrinter(IPluginManager window, SessionPlugin plugin) {
        super(window, plugin, false, true);
    }

    @Override
    public String getName() {
        return I18n.get("Kampfrichter-Laufliste");
    }
}