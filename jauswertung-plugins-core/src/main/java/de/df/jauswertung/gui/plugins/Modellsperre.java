package de.df.jauswertung.gui.plugins;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Keeps copies and marked changes of the competition apart. Only the start of a change waits, for a running copy; a copy
 * never waits, because it is made on the EDT and a change may need the EDT before it ends.
 */
final class Modellsperre {

    private int aenderungen = 0;

    synchronized Modellaenderung beginneAenderung() {
        aenderungen++;
        AtomicBoolean offen = new AtomicBoolean(true);
        return () -> {
            if (offen.getAndSet(false)) {
                beendeAenderung();
            }
        };
    }

    private synchronized void beendeAenderung() {
        aenderungen--;
    }

    synchronized <T> Optional<T> kopiere(Supplier<T> kopie) {
        return aenderungen > 0 ? Optional.empty() : Optional.of(kopie.get());
    }
}
