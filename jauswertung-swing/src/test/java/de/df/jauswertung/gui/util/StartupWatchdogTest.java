package de.df.jauswertung.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class StartupWatchdogTest {

    private static final Duration SHORT = Duration.ofMillis(50);

    private final BlockingQueue<String> reports = new LinkedBlockingQueue<>();
    private final CountDownLatch release = new CountDownLatch(1);

    @AfterEach
    void releaseHangingThread() {
        release.countDown();
    }

    @Test
    void hangingStartupIsReportedWithTheStacksOfAllThreads() throws InterruptedException {
        Thread hanging = new Thread(this::hangingStep, "hanging-step");
        hanging.start();

        new StartupWatchdog(SHORT, 1, reports::add).start();

        String report = reports.poll(10, TimeUnit.SECONDS);
        assertNotNull(report);
        assertTrue(report.contains("\"hanging-step\""), report);
        assertTrue(report.contains("StartupWatchdogTest.hangingStep"), report);
    }

    @Test
    void numberOfReportsIsLimited() throws InterruptedException {
        StartupWatchdog watchdog = new StartupWatchdog(SHORT, 2, reports::add);
        watchdog.start();

        watchdog.join(10_000);

        assertEquals(2, reports.size());
    }

    @Test
    void finishedStartupIsNotReported() throws InterruptedException {
        StartupWatchdog watchdog = new StartupWatchdog(Duration.ofSeconds(1), 1, reports::add);
        watchdog.start();

        watchdog.finished();
        watchdog.join(10_000);

        assertNull(reports.poll());
    }

    private void hangingStep() {
        try {
            release.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
