package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AtomaresSpeichernTest {

    private static final byte[] ALTER_INHALT = "letzter guter Stand".getBytes();

    private static final class NichtSchreibbar implements Serializable {

        private void writeObject(ObjectOutputStream out) throws IOException {
            throw new IOException("Schreiben schlägt fehl");
        }
    }

    @Test
    void fehlgeschlagenesSpeichernLaesstDieAlteDateiUnveraendert(@TempDir Path temp) throws IOException {
        Path datei = temp.resolve("wettkampf.wk");
        Files.write(datei, ALTER_INHALT);

        assertFalse(OutputManager.speichereObject(datei.toString(), new NichtSchreibbar()));

        assertArrayEquals(ALTER_INHALT, Files.readAllBytes(datei));
    }

    @Test
    void fehlgeschlagenesSpeichernHinterlaesstKeineTemporaereDatei(@TempDir Path temp) throws IOException {
        Path datei = temp.resolve("wettkampf.wk");
        Files.write(datei, ALTER_INHALT);

        OutputManager.speichereObject(datei.toString(), new NichtSchreibbar());

        assertEquals(List.of(datei), dateienIn(temp));
    }

    @Test
    void erfolgreichesSpeichernErsetztDieDateiOhneTemporaereDatei(@TempDir Path temp) throws IOException {
        Path datei = temp.resolve("wettkampf.wk");
        Files.write(datei, ALTER_INHALT);

        assertTrue(OutputManager.speichereObject(datei.toString(), "neuer Stand"));

        assertEquals("neuer Stand", InputManager.ladeObject(datei.toString()));
        assertEquals(List.of(datei), dateienIn(temp));
    }

    private static List<Path> dateienIn(Path verzeichnis) throws IOException {
        try (Stream<Path> dateien = Files.list(verzeichnis)) {
            return dateien.toList();
        }
    }
}
