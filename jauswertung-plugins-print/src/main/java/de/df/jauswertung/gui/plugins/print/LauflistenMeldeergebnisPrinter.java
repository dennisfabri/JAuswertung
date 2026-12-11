package de.df.jauswertung.gui.plugins.print;

import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.plugin.IPluginManager;

class LauflistenMeldeergebnisPrinter extends ALauflistenPrinter {

    public LauflistenMeldeergebnisPrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, true, true);
    }

    @Override
    public String getName() {
        return I18n.get("Registrationresult");
    }
}