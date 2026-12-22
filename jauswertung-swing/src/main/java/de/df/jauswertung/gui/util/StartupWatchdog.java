package de.df.jauswertung.gui.util;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import lombok.extern.slf4j.Slf4j;

/**
 * Writes the stacks of all threads to the log while the program start does not finish, so that the log of a hanging
 * start shows where it hangs.
 */
@Slf4j
public final class StartupWatchdog extends Thread {

    private static final Duration INTERVAL = Duration.ofSeconds(15);
    private static final int MAX_REPORTS = 3;

    private final Duration interval;
    private final int maxReports;
    private final Consumer<String> report;
    private final CountDownLatch finished = new CountDownLatch(1);

    public StartupWatchdog() {
        this(INTERVAL, MAX_REPORTS, log::warn);
    }

    StartupWatchdog(Duration interval, int maxReports, Consumer<String> report) {
        super("Startup watchdog");
        setDaemon(true);
        this.interval = interval;
        this.maxReports = maxReports;
        this.report = report;
    }

    public void finished() {
        finished.countDown();
    }

    @Override
    public void run() {
        try {
            for (int x = 1; x <= maxReports; x++) {
                if (finished.await(interval.toMillis(), TimeUnit.MILLISECONDS)) {
                    return;
                }
                report.accept("Startup has not finished after " + interval.multipliedBy(x).toSeconds()
                        + " seconds. Threads:" + describeThreads());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String describeThreads() {
        StringBuilder text = new StringBuilder();
        for (ThreadInfo thread : ManagementFactory.getThreadMXBean().dumpAllThreads(false, false)) {
            text.append("\n\"").append(thread.getThreadName()).append("\" ").append(thread.getThreadState());
            if (thread.getLockName() != null) {
                text.append(" on ").append(thread.getLockName());
            }
            if (thread.getLockOwnerName() != null) {
                text.append(" held by \"").append(thread.getLockOwnerName()).append('"');
            }
            for (StackTraceElement frame : thread.getStackTrace()) {
                text.append("\n\tat ").append(frame);
            }
        }
        return text.toString();
    }
}
