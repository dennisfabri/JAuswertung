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
public final class Kopiensicherung {

    private static final long WARTEZEIT = 500;

    private record Auftrag(String dateiname, Optional<AWettkampf<ASchwimmer>> kopie) {
    }

    private final SessionPlugin core;
    private boolean beendet = false;
    private boolean schreibt = false;

    public Kopiensicherung(SessionPlugin core) {
        this.core = core;
    }

    public synchronized boolean istBeendet() {
        return beendet;
    }

    /**
     * Tries again until a copy is possible.
     *
     * @param dateiname called on the EDT together with the copy, so that both belong to the same competition; no copy is
     *                  made if it returns null
     */
    public void sichere(Supplier<String> dateiname) {
        try {
            while (!istBeendet()) {
                Auftrag auftrag = EDTUtils.executeOnEDTwithReturn(() -> erstelleAuftrag(dateiname.get()));
                if (auftrag == null || auftrag.dateiname() == null) {
                    return;
                }
                if (auftrag.kopie().isPresent()) {
                    schreibe(auftrag.dateiname(), auftrag.kopie().get());
                    return;
                }
                Thread.sleep(WARTEZEIT);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            log.error("Could not save a copy of the competition", e);
        }
    }

    private Auftrag erstelleAuftrag(String dateiname) {
        return new Auftrag(dateiname, dateiname == null ? Optional.empty() : core.kopiereWettkampf());
    }

    private void schreibe(String dateiname, AWettkampf<ASchwimmer> kopie) {
        synchronized (this) {
            if (beendet) {
                return;
            }
            schreibt = true;
        }
        try {
            if (!core.saveCopyAs(dateiname, kopie)) {
                log.warn("Saving a copy to {} failed", dateiname);
            }
        } finally {
            synchronized (this) {
                schreibt = false;
                notifyAll();
            }
        }
    }

    /**
     * Waits for a file that is being written, but not for an outstanding copy: that one needs the EDT, which may be the
     * caller.
     */
    public synchronized void beende() {
        beendet = true;
        try {
            while (schreibt) {
                wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
