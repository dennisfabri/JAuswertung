package de.df.jauswertung.gui;

import java.awt.Toolkit;

import de.df.jauswertung.gui.plugins.PluginApplicationLauncher;
import de.df.jauswertung.util.Utils;
import de.df.jutils.plugin.JPanelContainer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class JAuswertungLauncher {

    private JAuswertungLauncher() {
    }

    public static void main(String[] args) {
        log.debug("Determining screen size");
        boolean smallScreen = Toolkit.getDefaultToolkit().getScreenSize().height < 1000;
        boolean singleDisplayMode = Utils.getPreferences().getBoolean("WindowMode",
                smallScreen ? JPanelContainer.SINGLE : JPanelContainer.DOUBLE);
        PluginApplicationLauncher.launch("JAuswertung", "plugins", "JAuswertungMainWindow", singleDisplayMode, args);
    }
}
