package de.df.jauswertung.gui.plugins;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jutils.gui.util.EDTUtils;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class BackupWriterTest {

    private final AWettkampf<?> copy = mock(AWettkampf.class);
    private SessionPlugin core;
    private BackupWriter backupWriter;

    @BeforeEach
    void setUp() {
        core = mock(SessionPlugin.class);
        doAnswer(_ -> EDTUtils.executeOnEDTwithReturn(() -> Optional.of(copy))).when(core).copyWettkampf();
        doReturn(true).when(core).saveCopyAs(any(), any());
        backupWriter = new BackupWriter(core);
    }

    @Test
    void schreibtDieKopieUnterDemAufDemEdtBestimmtenNamen() {
        backupWriter.save(() -> SwingUtilities.isEventDispatchThread() ? "edt.wk" : "hintergrund.wk");

        verify(core).saveCopyAs("edt.wk", copy);
    }

    @Test
    void ohneDateinamenWirdNichtKopiert() {
        backupWriter.save(() -> null);

        verify(core, never()).copyWettkampf();
        verify(core, never()).saveCopyAs(any(), any());
    }

    @Test
    void versuchtEsErneutWennGeradeKeineKopieMoeglichIst() {
        doReturn(Optional.empty()).doReturn(Optional.of(copy)).when(core).copyWettkampf();

        backupWriter.save(() -> "a.wk");

        verify(core).saveCopyAs("a.wk", copy);
    }

    @Test
    void eineFehlgeschlageneKopieBeendetDenAufruferNicht() {
        doAnswer(_ -> {
            throw new IllegalStateException("Kopieren schlägt fehl");
        }).when(core).copyWettkampf();

        backupWriter.save(() -> "a.wk");

        verify(core, never()).saveCopyAs(any(), any());
    }

    @Test
    void beendenAufDemEdtWartetNichtAufEineAusstehendeKopie() throws Exception {
        CompletableFuture<?>[] run = new CompletableFuture<?>[1];
        SwingUtilities.invokeAndWait(() -> {
            CompletableFuture<Thread> started = new CompletableFuture<>();
            run[0] = CompletableFuture.runAsync(() -> {
                started.complete(Thread.currentThread());
                backupWriter.save(() -> "a.wk");
            });
            while (started.join().getState() != Thread.State.WAITING) {
                Thread.onSpinWait();
            }

            backupWriter.finish();
        });

        run[0].join();
        assertTrue(backupWriter.isFinished());
        verify(core, never()).saveCopyAs(any(), any());
    }

    @Test
    void beendenWartetAufEineDateiDieGeradeGeschriebenWird() {
        CountDownLatch proceed = new CountDownLatch(1);
        doAnswer(_ -> {
            proceed.await();
            return true;
        }).when(core).saveCopyAs(any(), any());
        CompletableFuture<Void> run = CompletableFuture.runAsync(() -> backupWriter.save(() -> "a.wk"));
        verify(core, timeout(5000)).saveCopyAs("a.wk", copy);

        CompletableFuture<Void> end = CompletableFuture.runAsync(backupWriter::finish);
        assertThrows(TimeoutException.class, () -> end.get(300, TimeUnit.MILLISECONDS));
        assertFalse(run.isDone());

        proceed.countDown();
        end.join();
        run.join();
    }
}
