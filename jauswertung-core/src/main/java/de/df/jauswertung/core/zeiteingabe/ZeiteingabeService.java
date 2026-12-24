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
public class ZeiteingabeService {

    private final WettkampfSession session;
    private final ChangeEvents changeEvents;

    public ZeiteingabeService(WettkampfSession session, ChangeEvents changeEvents) {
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
    public ZeitpruefungResult pruefeZeit(ASchwimmer schwimmer, int disziplin, int zeit) {
        return SchwimmerUtils.checkTime(schwimmer, disziplin, zeit) ? ZeitpruefungResult.PLAUSIBEL
                : ZeitpruefungResult.SCHNELLER_ALS_REKORD;
    }

    public ZeitpruefungResult pruefeZeit(ASchwimmer schwimmer, OWDisziplin<?> runde, int zeit) {
        return pruefeZeit(schwimmer, runde.disziplin, zeit);
    }
}
