package de.df.jauswertung.gui.plugins;

/**
 * A marked change of the competition on a background thread. No copy of the competition is made until it is closed.
 */
public interface Modellaenderung extends AutoCloseable {

    @Override
    void close();
}
