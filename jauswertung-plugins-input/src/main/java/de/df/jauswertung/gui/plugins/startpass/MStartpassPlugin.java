package de.df.jauswertung.gui.plugins.startpass;

import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.gui.plugins.aselection.AMSelectionPlugin;

public class MStartpassPlugin extends AMSelectionPlugin {

    public MStartpassPlugin() {
        super("Startpasskontrolle", PropertyConstants.SUK_REGISTERED_POINTS_INDEX, new StartpassSelection());
    }
}