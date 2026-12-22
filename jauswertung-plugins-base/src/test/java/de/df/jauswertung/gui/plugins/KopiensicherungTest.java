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
class KopiensicherungTest {

    private final AWettkampf<?> kopie = mock(AWettkampf.class);
    private SessionPlugin core;
    private Kopiensicherung sicherung;

    @BeforeEach
    void vorbereiten() {
        core = mock(SessionPlugin.class);
        doAnswer(_ -> EDTUtils.executeOnEDTwithReturn(() -> Optional.of(kopie))).when(core).kopiereWettkampf();
        doReturn(true).when(core).saveCopyAs(any(), any());
        sicherung = new Kopiensicherung(core);
    }

    @Test
    void schreibtDieKopieUnterDemAufDemEdtBestimmtenNamen() {
        sicherung.sichere(() -> SwingUtilities.isEventDispatchThread() ? "edt.wk" : "hintergrund.wk");

        verify(core).saveCopyAs("edt.wk", kopie);
    }

    @Test
    void ohneDateinamenWirdNichtKopiert() {
        sicherung.sichere(() -> null);

        verify(core, never()).kopiereWettkampf();
        verify(core, never()).saveCopyAs(any(), any());
    }

    @Test
    void versuchtEsErneutWennGeradeKeineKopieMoeglichIst() {
        doReturn(Optional.empty()).doReturn(Optional.of(kopie)).when(core).kopiereWettkampf();

        sicherung.sichere(() -> "a.wk");

        verify(core).saveCopyAs("a.wk", kopie);
    }

    @Test
    void eineFehlgeschlageneKopieBeendetDenAufruferNicht() {
        doAnswer(_ -> {
            throw new IllegalStateException("Kopieren schlägt fehl");
        }).when(core).kopiereWettkampf();

        sicherung.sichere(() -> "a.wk");

        verify(core, never()).saveCopyAs(any(), any());
    }

    @Test
    void beendenAufDemEdtWartetNichtAufEineAusstehendeKopie() throws Exception {
        CompletableFuture<?>[] lauf = new CompletableFuture<?>[1];
        SwingUtilities.invokeAndWait(() -> {
            CompletableFuture<Thread> gestartet = new CompletableFuture<>();
            lauf[0] = CompletableFuture.runAsync(() -> {
                gestartet.complete(Thread.currentThread());
                sicherung.sichere(() -> "a.wk");
            });
            while (gestartet.join().getState() != Thread.State.WAITING) {
                Thread.onSpinWait();
            }

            sicherung.beende();
        });

        lauf[0].join();
        assertTrue(sicherung.istBeendet());
        verify(core, never()).saveCopyAs(any(), any());
    }

    @Test
    void beendenWartetAufEineDateiDieGeradeGeschriebenWird() {
        CountDownLatch weiter = new CountDownLatch(1);
        doAnswer(_ -> {
            weiter.await();
            return true;
        }).when(core).saveCopyAs(any(), any());
        CompletableFuture<Void> lauf = CompletableFuture.runAsync(() -> sicherung.sichere(() -> "a.wk"));
        verify(core, timeout(5000)).saveCopyAs("a.wk", kopie);

        CompletableFuture<Void> ende = CompletableFuture.runAsync(sicherung::beende);
        assertThrows(TimeoutException.class, () -> ende.get(300, TimeUnit.MILLISECONDS));
        assertFalse(lauf.isDone());

        weiter.countDown();
        ende.join();
        lauf.join();
    }
}
