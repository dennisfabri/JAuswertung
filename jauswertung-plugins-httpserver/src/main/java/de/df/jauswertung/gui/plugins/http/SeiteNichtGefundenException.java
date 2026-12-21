package de.df.jauswertung.gui.plugins.http;

import java.io.IOException;

class SeiteNichtGefundenException extends IOException {

    SeiteNichtGefundenException(String adresse) {
        super(adresse);
    }
}
