package de.df.jauswertung.jteams;

import de.df.jauswertung.gui.plugins.PluginApplicationLauncher;
import de.df.jutils.plugin.JPanelContainer;

public final class JAuswertungTeammembersLauncher {

    private JAuswertungTeammembersLauncher() {
    }

    public static void main(String[] args) {
        PluginApplicationLauncher.launch("JTeams", "plugins-mmm", "JAuswertungTeammembersWindow", JPanelContainer.SINGLE,
                args);
    }
}
