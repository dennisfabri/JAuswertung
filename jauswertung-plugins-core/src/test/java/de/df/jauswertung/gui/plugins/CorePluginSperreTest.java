package de.df.jauswertung.gui.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.io.OutputManager;
import de.df.jutils.plugin.IPluginManager;

class CorePluginSperreTest {

    @TempDir
    Path verzeichnis;

    private String bisherigesTmpdir;
    private CorePlugin core;
    private CorePlugin zweiteInstanz;

    @BeforeEach
    void vorbereiten() throws IOException {
        bisherigesTmpdir = System.setProperty("java.io.tmpdir",
                Files.createDirectory(verzeichnis.resolve("sperren")).toString());
        core = createCore();
        zweiteInstanz = createCore();
    }

    @AfterEach
    void aufraeumen() {
        core.shutDown();
        zweiteInstanz.shutDown();
        System.setProperty("java.io.tmpdir", bisherigesTmpdir);
    }

    private static CorePlugin createCore() {
        String userDir = System.setProperty("user.dir",
                Path.of("..", "jauswertung-files", "src", "main", "resources").toAbsolutePath().toString());
        CorePlugin plugin;
        try {
            plugin = new CorePlugin();
        } finally {
            System.setProperty("user.dir", userDir);
        }
        plugin.setController((IPluginManager) Proxy.newProxyInstance(CorePluginSperreTest.class.getClassLoader(),
                new Class<?>[] { IPluginManager.class }, (proxy, method, args) -> null), "uid");
        return plugin;
    }

    private String datei(String name) {
        return verzeichnis.resolve(name).toString();
    }

    private String andereSchreibweise(String name) {
        return verzeichnis.resolve("sperren").resolve("..").resolve(name).toString();
    }

    private String gespeicherterWettkampf(String name) {
        String datei = datei(name);
        assertTrue(OutputManager.speichereWettkampf(datei, core.getWettkampf()));
        return datei;
    }

    @Test
    void nachFehlgeschlagenemLadenLaesstSichDieDateiOeffnen() throws IOException {
        String datei = datei("a.wk");
        Files.writeString(Path.of(datei), "kein Wettkampf");
        assertFalse(core.load(datei));
        gespeicherterWettkampf("a.wk");

        assertTrue(core.load(datei));
    }

    @Test
    void nachEinerAusnahmeBeimLadenLaesstSichDieDateiOeffnen() {
        String datei = datei("a.wk");
        assertTrue(OutputManager.speichereObject(datei, "kein Wettkampf"));
        assertThrows(ClassCastException.class, () -> core.load(datei));
        gespeicherterWettkampf("a.wk");

        assertTrue(core.load(datei));
    }

    @Test
    void nachFehlgeschlagenemSpeichernUnterGelingtDerNaechsteVersuch() throws IOException {
        String datei = datei("neu/a.wk");
        assertFalse(core.saveAs(datei));
        Files.createDirectory(verzeichnis.resolve("neu"));

        assertTrue(core.saveAs(datei));
    }

    @Test
    void speichernUnterMitFalscherEndungBehaeltDieSperreDerOffenenDatei() {
        String offen = datei("a.wk");
        assertTrue(core.saveAs(offen));

        assertThrows(IllegalArgumentException.class, () -> core.saveAs(datei("a.txt")));

        assertEquals(offen, core.getFilename());
        assertFalse(zweiteInstanz.load(offen));
        assertThrows(IllegalArgumentException.class, () -> zweiteInstanz.saveAs(datei("a.txt")));
    }

    @Test
    void ladenDerOffenenDateiInAndererSchreibweiseAendertNichts() {
        String datei = gespeicherterWettkampf("a.wk");
        assertTrue(core.load(datei));
        AWettkampf<?> offen = core.getWettkampf();

        assertTrue(core.load(andereSchreibweise("a.wk")));

        assertSame(offen, core.getWettkampf());
        assertEquals(datei, core.getFilename());
    }

    @Test
    void speichernUnterDerOffenenDateiInAndererSchreibweiseSpeichertSie() throws IOException {
        String datei = datei("a.wk");
        assertTrue(core.saveAs(datei));
        Files.delete(Path.of(datei));

        assertTrue(core.saveAs(andereSchreibweise("a.wk")));

        assertTrue(Files.exists(Path.of(datei)));
        assertEquals(datei, core.getFilename());
    }

    @Test
    void eineKopieDarfDieOffeneDateiErsetzenOhneDieSperreAbzugeben() {
        String datei = datei("a.wk");
        assertTrue(core.saveAs(datei));

        assertTrue(core.saveCopyAs(datei, core.getWettkampf()));
        assertTrue(core.saveCopyAs(andereSchreibweise("a.wk"), core.getWettkampf()));

        assertFalse(zweiteInstanz.load(datei));
    }

    @Test
    void eineZweiteInstanzBekommtDieOffeneDateiInKeinerSchreibweise() {
        assertTrue(core.saveAs(datei("a.wk")));

        assertFalse(zweiteInstanz.load(andereSchreibweise("a.wk")));
        assertFalse(zweiteInstanz.saveAs(andereSchreibweise("a.wk")));
        assertFalse(zweiteInstanz.saveCopyAs(andereSchreibweise("a.wk"), zweiteInstanz.getWettkampf()));
    }

    @Test
    void nachDemWechselDerDateiIstDieVorherigeFrei() {
        String vorher = datei("a.wk");
        assertTrue(core.saveAs(vorher));
        assertTrue(core.saveAs(datei("b.wk")));

        assertTrue(zweiteInstanz.load(vorher));
    }
}
