package de.df.jauswertung.gui.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class SessionPluginModellaenderungTest {

    private static volatile Runnable beimKopieren;

    record Beobachter(int wert) {
        Beobachter {
            beimKopieren.run();
        }
    }

    private SessionPlugin core;

    @BeforeEach
    void vorbereiten() {
        beimKopieren = () -> {
        };
        String userDir = System.setProperty("user.dir",
                Path.of("..", "jauswertung-files", "src", "main", "resources").toAbsolutePath().toString());
        try {
            core = new SessionPlugin();
        } finally {
            System.setProperty("user.dir", userDir);
        }
        core.setController((IPluginManager) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { IPluginManager.class }, (proxy, method, args) -> null), "uid");
        EinzelWettkampf wk = new EinzelWettkampf(new Regelwerk(1, true, FormelDLRG2007.ID), new Strafen());
        wk.setProperty("Beobachter", new Beobachter(1));
        core.setWettkampf(wk, false);
    }

    @AfterEach
    void aufraeumen() {
        core.shutDown();
    }

    @Test
    void dieKopieEntstehtAufDemEdt() {
        CompletableFuture<Boolean> aufEdt = new CompletableFuture<>();
        beimKopieren = () -> aufEdt.complete(SwingUtilities.isEventDispatchThread());

        assertNotSame(core.getWettkampf(), core.kopiereWettkampf().orElseThrow());

        assertTrue(aufEdt.join());
    }

    @Test
    void waehrendEinerAenderungGibtEsKeineKopieUndDerEdtBleibtFrei() {
        try (var _ = core.beginneModellaenderung()) {
            assertTrue(core.kopiereWettkampf().isEmpty());
            assertTrue(EDTUtils.executeOnEDTwithReturn(() -> core.kopiereWettkampf().isEmpty()));
        }

        assertTrue(core.kopiereWettkampf().isPresent());
    }

    @Test
    void nachEinerAusnahmeInDerAenderungGibtEsWiederKopien() {
        assertThrows(IllegalStateException.class, () -> {
            try (var _ = core.beginneModellaenderung()) {
                assertTrue(core.kopiereWettkampf().isEmpty());
                throw new IllegalStateException("Änderung schlägt fehl");
            }
        });

        assertTrue(core.kopiereWettkampf().isPresent());
    }

    @Test
    void doppeltesSchliessenBeendetKeineAndereAenderung() {
        Modellaenderung erste = core.beginneModellaenderung();
        Modellaenderung zweite = core.beginneModellaenderung();

        erste.close();
        erste.close();
        assertTrue(core.kopiereWettkampf().isEmpty());

        zweite.close();
        assertTrue(core.kopiereWettkampf().isPresent());
    }

    @Test
    void eineAenderungWartetAufDieLaufendeKopie() throws Exception {
        CountDownLatch kopiert = new CountDownLatch(1);
        CountDownLatch weiter = new CountDownLatch(1);
        beimKopieren = () -> {
            kopiert.countDown();
            warte(weiter);
        };
        CompletableFuture<Boolean> kopie = CompletableFuture.supplyAsync(() -> core.kopiereWettkampf().isPresent());
        warte(kopiert);

        CompletableFuture<Modellaenderung> aenderung = CompletableFuture.supplyAsync(core::beginneModellaenderung);
        assertThrows(TimeoutException.class, () -> aenderung.get(300, TimeUnit.MILLISECONDS));
        assertFalse(kopie.isDone());

        weiter.countDown();
        aenderung.get().close();
        assertTrue(kopie.get());
    }

    @Test
    void nachEinerFehlgeschlagenenKopieSindAenderungenMoeglich() {
        beimKopieren = () -> {
            throw new IllegalStateException("Kopieren schlägt fehl");
        };
        assertThrows(RuntimeException.class, () -> core.kopiereWettkampf());
        beimKopieren = () -> {
        };

        core.beginneModellaenderung().close();

        assertEquals(new Beobachter(1), core.kopiereWettkampf().orElseThrow().getProperty("Beobachter"));
    }

    private static void warte(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
