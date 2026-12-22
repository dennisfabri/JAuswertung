package de.df.jauswertung.gui.plugins.teammembersinput;

import de.df.jauswertung.gui.plugins.AFilePlugin;
import de.df.jauswertung.core.session.Filemode;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.io.FileFilters;

public class MFilePlugin extends AFilePlugin<SessionPlugin> {

    public MFilePlugin() {
        super("de.df.jauswertung.core", FileFilters.FF_TEAMMEMBERS, "Competition", "Teammembers", null);
    }

    @Override
    protected void prepare(SessionPlugin core) {
        core.setMode(Filemode.Teammembers);
    }
}
