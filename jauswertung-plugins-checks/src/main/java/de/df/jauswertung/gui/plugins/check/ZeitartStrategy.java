package de.df.jauswertung.gui.plugins.check;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.util.valueobjects.TimeStatus;

/**
 * Which time a check list of times shows and how it takes a corrected one: the results
 * ({@link ErgebniszeitenStrategy}) or the registration times ({@link MeldezeitenStrategy}).
 */
interface ZeitartStrategy {

    int getZeit(ASchwimmer s, int disziplin);

    void setZeit(ASchwimmer s, int disziplin, int zeit);

    /** Whether the stored time of the swimmer needs no confirmation. */
    boolean istPlausibel(ASchwimmer s, int disziplin);

    <T extends ASchwimmer> TimeStatus getStatus(AWettkampf<T> wk, T s, int disziplin);

    /** Times of competitions with heats per round are entered per round, not in the competition's times. */
    boolean isGeprueft(AWettkampf<?> wk);

    boolean hatStrafen();
}
