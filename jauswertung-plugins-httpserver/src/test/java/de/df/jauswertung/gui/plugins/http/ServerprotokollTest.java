package de.df.jauswertung.gui.plugins.http;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.SocketException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class ServerprotokollTest {

    private final Logger logger = (Logger) LoggerFactory.getLogger(Serverprotokoll.class);
    private final ListAppender<ILoggingEvent> eintraege = new ListAppender<>();
    private final Serverprotokoll protokoll = new Serverprotokoll();

    @BeforeEach
    void mitschreiben() {
        eintraege.start();
        logger.addAppender(eintraege);
    }

    @AfterEach
    void mitschreibenBeenden() {
        logger.detachAppender(eintraege);
    }

    private List<Level> fehler() {
        return eintraege.list.stream().map(ILoggingEvent::getLevel).filter(Level.ERROR::equals).toList();
    }

    @Test
    void einAusfallDesLaufendenServersIstEinFehler() {
        protokoll.onError(new SocketException("Socket closed"));

        assertEquals(List.of(Level.ERROR), fehler());
    }

    @Test
    void einAndererFehlerBeimBeendenBleibtEinFehler() {
        protokoll.beende();

        protokoll.onError(new IOException("Too many open files"));

        assertEquals(List.of(Level.ERROR), fehler());
    }
}
