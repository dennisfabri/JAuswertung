package de.df.jauswertung.gui.plugins;

import de.df.jauswertung.core.events.UpdateEventConstants;
import de.df.jutils.plugin.UpdateEvent;

public final class UpdateEvents {

    public static final UpdateEvent EVERYTHING_CHANGED = new UpdateEvent("",
            UpdateEventConstants.REASON_EVERYTHING_CHANGED, null);

    private UpdateEvents() {
    }
}
