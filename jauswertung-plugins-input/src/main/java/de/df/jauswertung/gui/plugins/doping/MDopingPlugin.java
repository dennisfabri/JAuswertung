package de.df.jauswertung.gui.plugins.doping;

import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.gui.plugins.aselection.AMSelectionPlugin;

public class MDopingPlugin extends AMSelectionPlugin {

    public MDopingPlugin() {
        super("Dopingkontrolle", PropertyConstants.DOPING_REGISTERED_POINTS_INDEX, new DopingSelection());
    }

}