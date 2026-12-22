package de.df.jauswertung.gui.plugins.kampfrichter;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;
import org.lisasp.swing.filechooser.platform.FileChooserUtils;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.io.OutputManager;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.plugin.IPluginManager;

class JKampfrichterManagerLadenTest {

    @TempDir
    Path verzeichnis;

    @BeforeEach
    void brauchtEinenBildschirm() {
        assumeFalse(GraphicsEnvironment.isHeadless());
    }

    private String gespeichert(String name, Object inhalt) {
        String datei = verzeichnis.resolve(name).toString();
        assertTrue(OutputManager.speichereObject(datei, inhalt));
        return datei;
    }

    private static void lade(String datei, String grund) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            EinzelWettkampf wk = new EinzelWettkampf(new Regelwerk(1, true, "DLRG2007"), new Strafen());
            wk.setKampfrichterverwaltung(new KampfrichterVerwaltung());
            SessionPlugin core = mock(SessionPlugin.class);
            when(core.getWettkampf()).thenAnswer(_ -> wk);
            JFrame parent = new JFrame();
            JKampfrichterManager manager = null;
            try (MockedStatic<UIStateUtils> _ = mockStatic(UIStateUtils.class);
                    MockedStatic<FileChooserUtils> auswahl = mockStatic(FileChooserUtils.class);
                    MockedStatic<DialogUtils> dialoge = mockStatic(DialogUtils.class)) {
                manager = new JKampfrichterManager(parent, core, mock(IPluginManager.class));
                KampfrichterVerwaltung vorher = manager.kv;
                auswahl.when(() -> FileChooserUtils.openFile(any(), any(SimpleFileFilter.class))).thenReturn(datei);

                manager.laden();

                if (grund == null) {
                    dialoge.verifyNoInteractions();
                    assertNotSame(vorher, manager.kv);
                } else {
                    dialoge.verify(() -> DialogUtils.warn(any(), eq("Öffnen fehlgeschlagen!"),
                            eq("Die Datei \"" + datei + "\" konnte nicht geöffnet werden"), eq(grund)));
                    assertSame(vorher, manager.kv);
                }
            } finally {
                if (manager != null) {
                    manager.dispose();
                }
                parent.dispose();
            }
        });
    }

    @Test
    void kampfrichterWerdenGeladen() throws Exception {
        lade(gespeichert("a.kr", new KampfrichterVerwaltung()), null);
    }

    @Test
    void eineFehlendeDateiWirdGemeldet() throws Exception {
        lade(verzeichnis.resolve("fehlt.kr").toString(), "Die Datei existiert nicht.");
    }

    @Test
    void eineBeschaedigteDateiWirdGemeldet() throws Exception {
        lade(Files.writeString(verzeichnis.resolve("a.kr"), "kein XML").toString(),
                "Die Datei ist beschädigt oder stammt aus einer nicht unterstützten Version.");
    }

    @Test
    void einAndererInhaltWirdGemeldet() throws Exception {
        lade(gespeichert("a.kr", new Regelwerk(1, true, "DLRG2007")), "Die Datei enthält keine Kampfrichter.");
    }
}
