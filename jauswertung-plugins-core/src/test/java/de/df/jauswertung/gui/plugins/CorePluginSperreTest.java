package de.df.jauswertung.gui.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.abort;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitgliedermeldung;
import de.df.jauswertung.gui.plugins.CorePlugin.Filemode;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.io.exception.FileLoadException.Reason;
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
        return createCore(Filemode.Competition);
    }

    private static CorePlugin createCore(Filemode mode) {
        String userDir = System.setProperty("user.dir",
                Path.of("..", "jauswertung-files", "src", "main", "resources").toAbsolutePath().toString());
        CorePlugin plugin;
        try {
            plugin = new CorePlugin();
            plugin.setMode(mode);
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

    private static FileLoadException assertLadefehler(Reason grund, CorePlugin plugin, String datei) {
        AWettkampf<?> offen = plugin.getWettkampf();
        String name = plugin.getFilename();

        FileLoadException e = assertThrows(FileLoadException.class, () -> plugin.load(datei));

        assertEquals(grund, e.getReason());
        assertSame(offen, plugin.getWettkampf());
        assertEquals(name, plugin.getFilename());
        return e;
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "ungueltig\0.wk", "fehlt.wk" })
    void eineDateiDieEsNichtGibtWirdNichtGefunden(String datei) {
        assertLadefehler(Reason.NOT_FOUND, core, datei);
    }

    @Test
    void einFehlgeschlagenesLadenBehaeltDieOffeneDateiUndIhreSperre() {
        String offen = datei("a.wk");
        assertTrue(core.saveAs(offen));

        assertLadefehler(Reason.NOT_FOUND, core, datei("fehlt.wk"));

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, offen);
    }

    @Test
    void eineNichtAnlegbareSperrdateiHeisstNichtBereitsGeoeffnet() {
        String datei = gespeicherterWettkampf("a.wk");
        System.setProperty("java.io.tmpdir", verzeichnis.resolve("fehlt").toString());

        assertLadefehler(Reason.NOT_LOCKABLE, core, datei);
    }

    @Test
    void einWettkampfEnthaeltKeineMannschaftsmitgliedermeldung() {
        CorePlugin teams = createCore(Filemode.Teammembers);

        FileLoadException e = assertLadefehler(Reason.WRONG_CONTENT, teams, gespeicherterWettkampf("a.wk"));

        assertEquals(Mannschaftsmitgliedermeldung.class, e.getExpectedContent());
    }

    @Test
    void eineMannschaftsmitgliedermeldungWirdGeladen() throws FileLoadException {
        CorePlugin teams = createCore(Filemode.Teammembers);
        String datei = datei("a.wkmm");
        assertTrue(teams.saveAs(datei));
        teams.shutDown();
        CorePlugin neu = createCore(Filemode.Teammembers);
        try {
            neu.load(datei);

            assertEquals(datei, neu.getFilename());
        } finally {
            neu.shutDown();
        }
    }

    @Test
    void nachFehlgeschlagenemLadenLaesstSichDieDateiOeffnen() throws Exception {
        String datei = datei("a.wk");
        Files.writeString(Path.of(datei), "kein Wettkampf");
        assertLadefehler(Reason.UNREADABLE, core, datei);
        gespeicherterWettkampf("a.wk");

        core.load(datei);

        assertEquals(datei, core.getFilename());
    }

    @Test
    void nachFalschemInhaltLaesstSichDieDateiOeffnen() throws FileLoadException {
        String datei = datei("a.wk");
        assertTrue(OutputManager.speichereObject(datei, "kein Wettkampf"));
        assertEquals(AWettkampf.class, assertLadefehler(Reason.WRONG_CONTENT, core, datei).getExpectedContent());
        gespeicherterWettkampf("a.wk");

        core.load(datei);

        assertEquals(datei, core.getFilename());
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
        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, offen);
        assertThrows(IllegalArgumentException.class, () -> zweiteInstanz.saveAs(datei("a.txt")));
    }

    @Test
    void ladenDerOffenenDateiInAndererSchreibweiseAendertNichts() throws FileLoadException {
        String datei = gespeicherterWettkampf("a.wk");
        core.load(datei);
        AWettkampf<?> offen = core.getWettkampf();

        core.load(andereSchreibweise("a.wk"));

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

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, datei);
    }

    @Test
    void eineZweiteInstanzBekommtDieOffeneDateiInKeinerSchreibweise() {
        assertTrue(core.saveAs(datei("a.wk")));

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, andereSchreibweise("a.wk"));
        assertFalse(zweiteInstanz.saveAs(andereSchreibweise("a.wk")));
        assertFalse(zweiteInstanz.saveCopyAs(andereSchreibweise("a.wk"), zweiteInstanz.getWettkampf()));
    }

    @Test
    void speichernUeberEinenSymbolischenLinkBehaeltDieSperre() throws Exception {
        String ziel = gespeicherterWettkampf("ziel.wk");
        String link = symbolischerLink("link.wk", ziel);
        core.load(link);

        assertTrue(core.save());

        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, link);
        assertLadefehler(Reason.ALREADY_OPEN, zweiteInstanz, ziel);
    }

    private String symbolischerLink(String name, String ziel) {
        try {
            return Files.createSymbolicLink(verzeichnis.resolve(name), Path.of(ziel)).toString();
        } catch (IOException | UnsupportedOperationException e) {
            return abort("Symbolische Links sind hier nicht erlaubt: " + e);
        }
    }

    @Test
    void nachDemWechselDerDateiIstDieVorherigeFrei() throws FileLoadException {
        String vorher = datei("a.wk");
        assertTrue(core.saveAs(vorher));
        assertTrue(core.saveAs(datei("b.wk")));

        zweiteInstanz.load(vorher);

        assertEquals(vorher, zweiteInstanz.getFilename());
    }
}
