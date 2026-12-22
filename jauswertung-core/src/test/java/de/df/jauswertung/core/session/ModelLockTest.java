package de.df.jauswertung.core.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ModelLockTest {

    private final ModelLock lock = new ModelLock();

    @Test
    void ohneAenderungEntstehtEineKopie() {
        assertEquals(Optional.of("copy"), lock.copy(() -> "copy"));
    }

    @Test
    void waehrendEinerAenderungEntstehtKeineKopie() {
        try (var _ = lock.startChange()) {
            assertEquals(Optional.empty(), lock.copy(() -> "copy"));
        }

        assertEquals(Optional.of("copy"), lock.copy(() -> "copy"));
    }

    @Test
    void nachEinerAusnahmeInDerAenderungGibtEsWiederKopien() {
        assertThrows(IllegalStateException.class, () -> {
            try (var _ = lock.startChange()) {
                throw new IllegalStateException("change fails");
            }
        });

        assertTrue(lock.copy(() -> "copy").isPresent());
    }

    @Test
    void erstNachDerLetztenAenderungGibtEsWiederKopien() {
        ModelChange first = lock.startChange();
        ModelChange second = lock.startChange();

        first.close();
        assertTrue(lock.copy(() -> "copy").isEmpty());

        second.close();
        assertTrue(lock.copy(() -> "copy").isPresent());
    }

    @Test
    void doppeltesSchliessenBeendetKeineAndereAenderung() {
        ModelChange first = lock.startChange();
        ModelChange second = lock.startChange();

        first.close();
        first.close();
        assertTrue(lock.copy(() -> "copy").isEmpty());

        second.close();
        assertTrue(lock.copy(() -> "copy").isPresent());
    }

    @Test
    void eineAenderungWartetAufDieLaufendeKopie() throws Exception {
        CountDownLatch copying = new CountDownLatch(1);
        CountDownLatch proceed = new CountDownLatch(1);
        CompletableFuture<Optional<String>> copy = CompletableFuture.supplyAsync(() -> lock.copy(() -> {
            copying.countDown();
            awaitLatch(proceed);
            return "copy";
        }));
        awaitLatch(copying);

        CompletableFuture<ModelChange> change = CompletableFuture.supplyAsync(lock::startChange);
        try {
            assertThrows(TimeoutException.class, () -> change.get(300, TimeUnit.MILLISECONDS));
            assertFalse(copy.isDone());
        } finally {
            proceed.countDown();
        }
        change.get().close();
        assertEquals(Optional.of("copy"), copy.get());
    }

    @Test
    void nachEinerFehlgeschlagenenKopieSindAenderungenUndKopienMoeglich() {
        assertThrows(IllegalStateException.class, () -> lock.copy(() -> {
            throw new IllegalStateException("copy fails");
        }));

        lock.startChange().close();

        assertTrue(lock.copy(() -> "copy").isPresent());
    }

    private static void awaitLatch(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
