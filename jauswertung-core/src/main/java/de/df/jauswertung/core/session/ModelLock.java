package de.df.jauswertung.core.session;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Keeps copies and marked changes of the competition apart. Only the start of a change waits, for a running copy; a copy
 * never waits, because it is made on the EDT and a change may need the EDT before it ends.
 */
public final class ModelLock {

    private int openChanges = 0;
    public synchronized ModelChange startChange() {
        openChanges++;
        AtomicBoolean open = new AtomicBoolean(true);
        return () -> {
            if (open.getAndSet(false)) {
                finishChange();
            }
        };
    }

    private synchronized void finishChange() {
        openChanges--;
    }

    public synchronized <T> Optional<T> copy(Supplier<T> copier) {
        return openChanges > 0 ? Optional.empty() : Optional.of(copier.get());
    }
}
