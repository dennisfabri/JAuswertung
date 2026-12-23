package de.df.jauswertung.gui.plugins.check;

import java.awt.Window;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.util.valueobjects.TimeStatus;

/**
 * Which time a check list of times shows and how it takes a corrected one: the results ({@link Ergebniszeiten}) or
 * the registration times ({@link Meldezeiten}).
 */
interface Zeitart {

    int getZeit(ASchwimmer s, int disziplin);

    void setZeit(ASchwimmer s, int disziplin, int zeit);

    /**
     * Asks about an implausible time after it has been entered.
     *
     * @return false if the user wants to correct it
     */
    boolean bestaetige(Window parent, ASchwimmer s, int disziplin);

    <T extends ASchwimmer> TimeStatus getStatus(AWettkampf<T> wk, T s, int disziplin);

    /** Times of competitions with heats per round are entered per round, not in the competition's times. */
    boolean isGeprueft(AWettkampf<?> wk);

    boolean hatStrafen();

    /** Changes that {@link JMissingInputFrame} still has to report when it closes. */
    boolean hasChanged();

    void unsetChanged();
}
