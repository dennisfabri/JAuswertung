package de.df.jauswertung.gui.plugins.http;

import java.io.IOException;

/**
 * The code that failed reports only that it failed and has already logged the cause with its stack trace.
 */
class BereitsProtokollierterFehlerException extends IOException {

    BereitsProtokollierterFehlerException(String message) {
        super(message);
    }
}
