package de.df.jauswertung.core.zeiteingabe;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;

import de.df.jauswertung.core.session.ChangeEvents;
import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.daten.ASchwimmer;

/**
 * Entering the time (or place) of a swimmer in a discipline of the current competition.
 */
public class Zeiteingabe {

    private final WettkampfSession session;
    private final ChangeEvents changeEvents;

    public Zeiteingabe(WettkampfSession session, ChangeEvents changeEvents) {
        this.session = session;
        this.changeEvents = changeEvents;
    }

    /**
     * @param zeit time in hundredths of a second, or the place if the scoring uses places; 0 deletes the time
     */
    public void setZeit(ASchwimmer schwimmer, int disziplin, int zeit) {
        try (var _ = session.startModelChange()) {
            schwimmer.setZeit(disziplin, zeit);
        }
        changeEvents.publish("ChangeTime", REASON_POINTS_CHANGED, schwimmer, disziplin);
    }
}
