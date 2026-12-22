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

import de.df.jauswertung.core.session.ModelChange;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class SessionPluginModelChangeTest {

    private static volatile Runnable onCopy;

    record Probe(int value) {
        Probe {
            onCopy.run();
        }
    }

    private SessionPlugin core;

    @BeforeEach
    void setUp() {
        onCopy = () -> {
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
        wk.setProperty("Probe", new Probe(1));
        core.setWettkampf(wk, false);
    }

    @AfterEach
    void tearDown() {
        core.shutDown();
    }

    @Test
    void dieKopieEntstehtAufDemEdt() {
        CompletableFuture<Boolean> onEdt = new CompletableFuture<>();
        onCopy = () -> onEdt.complete(SwingUtilities.isEventDispatchThread());

        assertNotSame(core.getWettkampf(), core.copyWettkampf().orElseThrow());

        assertTrue(onEdt.join());
    }

    @Test
    void waehrendEinerAenderungGibtEsKeineKopieUndDerEdtBleibtFrei() {
        try (var _ = core.startModelChange()) {
            assertTrue(core.copyWettkampf().isEmpty());
            assertTrue(EDTUtils.executeOnEDTwithReturn(() -> core.copyWettkampf().isEmpty()));
        }

        assertTrue(core.copyWettkampf().isPresent());
    }

    @Test
    void nachEinerAusnahmeInDerAenderungGibtEsWiederKopien() {
        assertThrows(IllegalStateException.class, () -> {
            try (var _ = core.startModelChange()) {
                assertTrue(core.copyWettkampf().isEmpty());
                throw new IllegalStateException("Änderung schlägt fehl");
            }
        });

        assertTrue(core.copyWettkampf().isPresent());
    }

    @Test
    void doppeltesSchliessenBeendetKeineAndereAenderung() {
        ModelChange first = core.startModelChange();
        ModelChange second = core.startModelChange();

        first.close();
        first.close();
        assertTrue(core.copyWettkampf().isEmpty());

        second.close();
        assertTrue(core.copyWettkampf().isPresent());
    }

    @Test
    void eineAenderungWartetAufDieLaufendeKopie() throws Exception {
        CountDownLatch copied = new CountDownLatch(1);
        CountDownLatch proceed = new CountDownLatch(1);
        onCopy = () -> {
            copied.countDown();
            awaitLatch(proceed);
        };
        CompletableFuture<Boolean> copy = CompletableFuture.supplyAsync(() -> core.copyWettkampf().isPresent());
        awaitLatch(copied);

        CompletableFuture<ModelChange> change = CompletableFuture.supplyAsync(core::startModelChange);
        assertThrows(TimeoutException.class, () -> change.get(300, TimeUnit.MILLISECONDS));
        assertFalse(copy.isDone());

        proceed.countDown();
        change.get().close();
        assertTrue(copy.get());
    }

    @Test
    void nachEinerFehlgeschlagenenKopieSindAenderungenMoeglich() {
        onCopy = () -> {
            throw new IllegalStateException("Kopieren schlägt fehl");
        };
        assertThrows(RuntimeException.class, () -> core.copyWettkampf());
        onCopy = () -> {
        };

        core.startModelChange().close();

        assertEquals(new Probe(1), core.copyWettkampf().orElseThrow().getProperty("Probe"));
    }

    private static void awaitLatch(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
