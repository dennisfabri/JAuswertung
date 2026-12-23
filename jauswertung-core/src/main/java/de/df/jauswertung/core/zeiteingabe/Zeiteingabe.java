package de.df.jauswertung.core.zeiteingabe;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;

import de.df.jauswertung.core.session.ChangeEvents;
import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.laufliste.OWDisziplin;
import de.df.jauswertung.util.SchwimmerUtils;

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
        setZeitWithoutEvent(schwimmer, disziplin, zeit);
        changeEvents.publish("ChangeTime", REASON_POINTS_CHANGED, schwimmer, disziplin);
    }

    /**
     * For entries that collect several changes and publish them together (the check list sends one event when it
     * closes); the caller publishes the change.
     *
     * @param zeit time in hundredths of a second, or the place if the scoring uses places; 0 deletes the time
     */
    public void setZeitWithoutEvent(ASchwimmer schwimmer, int disziplin, int zeit) {
        try (var _ = session.startModelChange()) {
            schwimmer.setZeit(disziplin, zeit);
        }
    }

    /**
     * In competitions with heats the time belongs to a round of a discipline; the change names the discipline.
     *
     * @param zeit time in hundredths of a second, or the place if the scoring uses places; 0 deletes the time
     */
    public void setZeit(ASchwimmer schwimmer, OWDisziplin<?> runde, int zeit) {
        try (var _ = session.startModelChange()) {
            schwimmer.setZeit(runde.getId(), zeit);
        }
        changeEvents.publish("ChangeTime", REASON_POINTS_CHANGED, schwimmer, runde.disziplin);
    }

    /**
     * Checks a time before or after it is stored; stores nothing.
     */
    public Zeitpruefung pruefeZeit(ASchwimmer schwimmer, int disziplin, int zeit) {
        return SchwimmerUtils.checkTime(schwimmer, disziplin, zeit) ? Zeitpruefung.PLAUSIBEL
                : Zeitpruefung.SCHNELLER_ALS_REKORD;
    }

    public Zeitpruefung pruefeZeit(ASchwimmer schwimmer, OWDisziplin<?> runde, int zeit) {
        return pruefeZeit(schwimmer, runde.disziplin, zeit);
    }
}
