package de.df.jauswertung.gui.plugins;

import java.util.Optional;
import java.util.function.Supplier;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jutils.gui.util.EDTUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * Writes copies of the competition from a background thread.
 */
@Slf4j
public final class BackupWriter {

    private static final long RETRY_DELAY = 500;

    private record Job(String filename, Optional<AWettkampf<ASchwimmer>> copy) {
    }

    private final SessionPlugin core;
    private boolean finished = false;
    private boolean writing = false;

    public BackupWriter(SessionPlugin core) {
        this.core = core;
    }

    public synchronized boolean isFinished() {
        return finished;
    }

    /**
     * Tries again until a copy is possible.
     *
     * @param filename called on the EDT together with the copy, so that both belong to the same competition; no copy is
     *                 made if it returns null
     */
    public void save(Supplier<String> filename) {
        try {
            while (!isFinished()) {
                Job job = EDTUtils.executeOnEDTwithReturn(() -> createJob(filename.get()));
                if (job == null || job.filename() == null) {
                    return;
                }
                if (job.copy().isPresent()) {
                    write(job.filename(), job.copy().get());
                    return;
                }
                Thread.sleep(RETRY_DELAY);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            log.error("Could not save a copy of the competition", e);
        }
    }

    private Job createJob(String filename) {
        return new Job(filename, filename == null ? Optional.empty() : core.copyWettkampf());
    }

    private void write(String filename, AWettkampf<ASchwimmer> copy) {
        synchronized (this) {
            if (finished) {
                return;
            }
            writing = true;
        }
        try {
            if (!core.saveCopyAs(filename, copy)) {
                log.warn("Saving a copy to {} failed", filename);
            }
        } finally {
            synchronized (this) {
                writing = false;
                notifyAll();
            }
        }
    }

    /**
     * Waits for a file that is being written, but not for an outstanding copy: that one needs the EDT, which may be the
     * caller.
     */
    public synchronized void finish() {
        finished = true;
        try {
            while (writing) {
                wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
