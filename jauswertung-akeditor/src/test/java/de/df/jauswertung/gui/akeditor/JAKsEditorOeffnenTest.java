package de.df.jauswertung.gui.akeditor;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.io.OutputManager;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.UIStateUtils;

class JAKsEditorOeffnenTest {

    private static final Path PROGRAMMVERZEICHNIS = Path.of("..", "jauswertung-files", "src", "main", "resources")
            .toAbsolutePath();

    @TempDir
    Path verzeichnis;

    private String bisherigesUserDir;

    @BeforeEach
    void vorbereiten() {
        assumeFalse(GraphicsEnvironment.isHeadless());
        bisherigesUserDir = System.setProperty("user.dir", PROGRAMMVERZEICHNIS.toString());
    }

    @AfterEach
    void aufraeumen() {
        if (bisherigesUserDir != null) {
            System.setProperty("user.dir", bisherigesUserDir);
        }
    }

    private static void oeffne(String datei, String grund) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class);
                    MockedStatic<DialogUtils> dialoge = mockStatic(DialogUtils.class)) {
                new JAKsEditor(datei).dispose();

                if (grund == null) {
                    dialoge.verifyNoInteractions();
                } else {
                    dialoge.verify(() -> DialogUtils.warn(any(),
                            eq("Die Datei \"" + datei + "\" konnte nicht geöffnet werden"), eq(grund)));
                }
            }
        });
    }

    @Test
    void einRegelwerkWirdGeoeffnet() throws Exception {
        oeffne(PROGRAMMVERZEICHNIS.resolve("aks").resolve("DLRG 2027.rwe").toString(), null);
    }

    @Test
    void eineFehlendeDateiWirdGemeldet() throws Exception {
        oeffne(verzeichnis.resolve("fehlt.rwe").toString(), "Die Datei existiert nicht.");
    }

    @Test
    void eineBeschaedigteDateiWirdGemeldet() throws Exception {
        oeffne(Files.writeString(verzeichnis.resolve("a.rwe"), "kein XML").toString(),
                "Die Datei ist beschädigt oder stammt aus einer nicht unterstützten Version.");
    }

    @Test
    void einAndererInhaltWirdGemeldet() throws Exception {
        String datei = verzeichnis.resolve("a.rwe").toString();
        assertTrue(OutputManager.speichereObject(datei, new KampfrichterVerwaltung()));

        oeffne(datei, "Die Datei enthält kein Regelwerk.");
    }
}
