package de.df.jauswertung.gui.plugins.file;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.AFilePlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.io.FileFilters;
import de.df.jutils.plugin.IPluginManager;

public class MFilePlugin extends AFilePlugin<SessionPlugin> {

    public MFilePlugin() {
        super("de.df.jauswertung.core", FileFilters.FF_COMPETITION, "Competition", null, MFilePlugin::neuerWettkampf);
    }

    @SuppressWarnings("rawtypes")
    private static void neuerWettkampf(IPluginManager controller, SessionPlugin core) {
        if (controller.acceptWarning()) {
            JNeuerWettkampf jnw = new JNeuerWettkampf(controller.getWindow());
            jnw.setVisible(true);
            AWettkampf wk = jnw.getWettkampf();
            if (wk != null) {
                core.setWettkampf(wk, true);
            }
        }
    }
}
