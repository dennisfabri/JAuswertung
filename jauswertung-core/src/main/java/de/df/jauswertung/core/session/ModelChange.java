package de.df.jauswertung.core.session;

/**
 * A marked change of the competition on a background thread. No copy of the competition is made until it is closed.
 */
public interface ModelChange extends AutoCloseable {

    @Override
    void close();
}
