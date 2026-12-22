package de.df.jauswertung.gui.plugins.http;

import java.io.InterruptedIOException;
import java.net.SocketException;
import java.net.SocketTimeoutException;

import org.apache.hc.core5.http.ConnectionClosedException;
import org.apache.hc.core5.http.ExceptionListener;
import org.apache.hc.core5.http.HttpConnection;

import lombok.extern.slf4j.Slf4j;

/**
 * Logs the failures of one server. Stopping it closes the socket it waits on, which arrives here as a failure.
 */
@Slf4j
class Serverprotokoll implements ExceptionListener {

    private volatile boolean beendet = false;

    void beende() {
        beendet = true;
    }

    @Override
    public void onError(Exception ex) {
        if (beendet && ex instanceof SocketException) {
            log.debug("HTTP server stopped: {}", ex.getMessage());
        } else {
            log.error("HTTP server failed", ex);
        }
    }

    @Override
    public void onError(HttpConnection conn, Exception ex) {
        if (ex instanceof SocketTimeoutException) {
            log.debug("HTTP connection timed out");
        } else if (ex instanceof InterruptedIOException) {
            log.debug("HTTP request interrupted: {}", ex.getMessage());
        } else if (ex instanceof ConnectionClosedException) {
            log.debug("HTTP connection closed: {}", ex.getMessage());
        } else {
            log.error("HTTP connection failed", ex);
        }
    }
}
