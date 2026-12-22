package de.df.jauswertung.gui.plugins.check;

import de.df.jauswertung.core.events.UpdateEventConstants;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.emergency.Check;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jutils.plugin.ANullPlugin;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EmergencyPlugin extends ANullPlugin {

    SessionPlugin core = null;

    @Override
    public void setController(IPluginManager plugincontroller, String pluginuid) {
        super.setController(plugincontroller, pluginuid);
        core = (SessionPlugin) plugincontroller.getFeature("de.df.jauswertung.core", pluginuid);
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        if (due.isReason(UpdateEventConstants.REASON_LOAD_WK)) {
            try {
                @SuppressWarnings("rawtypes")
                AWettkampf wk = core.getWettkampf();
                new Check(this, this.getController(), core, "2025").check(wk);
            } catch (Exception ex) {
                log.error("Emergency check failed", ex);
            }
        }
    }
}
