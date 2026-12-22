package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.io.exception.FileLoadException.Reason;

class InputManagerLadefehlerTest {

    @TempDir
    Path verzeichnis;

    private enum Inhalt {
        WETTKAMPF(AWettkampf.class), KAMPFRICHTER(KampfrichterVerwaltung.class), REGELWERK(Regelwerk.class);

        private final Class<?> typ;

        Inhalt(Class<?> typ) {
            this.typ = typ;
        }

        Object oeffne(String name) throws FileLoadException {
            return switch (this) {
                case WETTKAMPF -> InputManager.oeffneWettkampf(name);
                case KAMPFRICHTER -> InputManager.oeffneKampfrichter(name);
                case REGELWERK -> InputManager.oeffne(name, Regelwerk.class);
            };
        }

        Object beispiel() {
            return switch (this) {
                case WETTKAMPF -> wettkampf();
                case KAMPFRICHTER -> new KampfrichterVerwaltung();
                case REGELWERK -> new Regelwerk(1, true, "DLRG2007");
            };
        }
    }

    private static EinzelWettkampf wettkampf() {
        EinzelWettkampf wk = new EinzelWettkampf(new Regelwerk(1, true, "DLRG2007"), new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, ""));
        return wk;
    }

    private String datei(String name) {
        return verzeichnis.resolve(name).toString();
    }

    private String gespeichert(String name, Object inhalt) {
        assertTrue(OutputManager.speichereObject(datei(name), inhalt));
        return datei(name);
    }

    private String beschaedigt(String name, Object inhalt) throws IOException {
        Path datei = Path.of(gespeichert(name, inhalt));
        byte[] daten = Files.readAllBytes(datei);
        Files.write(datei, Arrays.copyOf(daten, daten.length / 3));
        return datei.toString();
    }

    private String zip(String name, String eintrag, String inhalt) throws IOException {
        try (OutputStream os = Files.newOutputStream(Path.of(datei(name))); ZipOutputStream zos = new ZipOutputStream(os)) {
            zos.putNextEntry(new ZipEntry(eintrag));
            zos.write(inhalt.getBytes(StandardCharsets.UTF_8));
        }
        return datei(name);
    }

    private static String xml(String datei) throws IOException {
        try (ZipFile zip = new ZipFile(datei)) {
            return new String(zip.getInputStream(zip.getEntry("data.xml")).readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static FileLoadException fehler(Inhalt inhalt, String name) {
        return assertThrows(FileLoadException.class, () -> inhalt.oeffne(name));
    }

    @ParameterizedTest
    @EnumSource
    void eineGueltigeDateiWirdGeladen(Inhalt inhalt) throws Exception {
        assertNotNull(inhalt.oeffne(gespeichert("a.dat", inhalt.beispiel())));
    }

    @ParameterizedTest
    @EnumSource
    void eineFehlendeDateiWirdNichtGefunden(Inhalt inhalt) {
        assertEquals(Reason.NOT_FOUND, fehler(inhalt, datei("fehlt.dat")).getReason());
    }

    @ParameterizedTest
    @EnumSource
    void ohneLeserechtFehltDieBerechtigung(Inhalt inhalt) throws IOException {
        assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"));
        String name = gespeichert("a.dat", inhalt.beispiel());
        Files.setPosixFilePermissions(Path.of(name), PosixFilePermissions.fromString("---------"));
        assumeFalse(Files.isReadable(Path.of(name)), "root may read every file");

        assertEquals(Reason.NO_ACCESS, fehler(inhalt, name).getReason());
    }

    @ParameterizedTest
    @EnumSource
    void eineAbgeschnitteneDateiIstNichtLesbar(Inhalt inhalt) throws IOException {
        FileLoadException e = fehler(inhalt, beschaedigt("a.dat", inhalt.beispiel()));

        assertAll(() -> assertEquals(Reason.UNREADABLE, e.getReason()), () -> assertNotNull(e.getCause()));
    }

    @ParameterizedTest
    @EnumSource
    void eineTextdateiIstNichtLesbar(Inhalt inhalt) throws IOException {
        Files.writeString(verzeichnis.resolve("a.dat"), "kein XML");

        assertEquals(Reason.UNREADABLE, fehler(inhalt, datei("a.dat")).getReason());
    }

    @ParameterizedTest
    @EnumSource
    void einAndererInhaltNenntDenErwarteten(Inhalt inhalt) {
        FileLoadException e = fehler(inhalt, gespeichert("a.dat", "anderer Inhalt"));

        assertAll(() -> assertEquals(Reason.WRONG_CONTENT, e.getReason()),
                () -> assertEquals(inhalt.typ, e.getExpectedContent()));
    }

    @ParameterizedTest
    @EnumSource
    void einFremdesArchivHatDenFalschenInhalt(Inhalt inhalt) throws IOException {
        assertEquals(Reason.WRONG_CONTENT, fehler(inhalt, zip("a.dat", "fremd.txt", "Text")).getReason());
    }

    @Test
    void einUnkomprimiertesRegelwerkWirdGeladen() throws Exception {
        Files.writeString(verzeichnis.resolve("a.rwe"), xml(gespeichert("b.rwe", Inhalt.REGELWERK.beispiel())));

        assertNotNull(InputManager.oeffne(datei("a.rwe"), Regelwerk.class));
    }

    @ParameterizedTest
    @EnumSource
    void eineDateiRelativZumProgrammverzeichnisWirdGeladen(Inhalt inhalt) throws Exception {
        gespeichert("nur-im-programmverzeichnis.dat", inhalt.beispiel());
        String userDir = System.setProperty("user.dir", verzeichnis.toString());
        try {
            assertNotNull(inhalt.oeffne("nur-im-programmverzeichnis.dat"));
        } finally {
            System.setProperty("user.dir", userDir);
        }
    }

    @Test
    void kampfrichterWerdenOhneEndungGefunden() throws Exception {
        gespeichert("a.kr", new KampfrichterVerwaltung());

        assertNotNull(InputManager.oeffneKampfrichter(datei("a")));
    }

    @Test
    void kampfrichterMitEndungErsetzenEineBeschaedigteDateiOhneEndung() throws Exception {
        beschaedigt("a", new KampfrichterVerwaltung());
        gespeichert("a.kr", new KampfrichterVerwaltung());

        assertNotNull(InputManager.oeffneKampfrichter(datei("a")));
    }

    @Test
    void eineBeschaedigteKampfrichterdateiMitErgaenzterEndungIstNichtLesbar() throws IOException {
        beschaedigt("a.kr", new KampfrichterVerwaltung());

        assertEquals(Reason.UNREADABLE, fehler(Inhalt.KAMPFRICHTER, datei("a")).getReason());
    }

    @Test
    void derFehlerEnthaeltKeineTeilnehmerdaten() throws IOException {
        String xml = xml(gespeichert("a.wk", wettkampf()));
        String geaendert = xml.replace("2010", "Geheim");
        assertFalse(xml.equals(geaendert));

        FileLoadException e = fehler(Inhalt.WETTKAMPF, zip("b.wk", "data.xml", geaendert));

        StringWriter text = new StringWriter();
        e.printStackTrace(new PrintWriter(text));
        assertAll(() -> assertEquals(Reason.UNREADABLE, e.getReason()),
                () -> assertFalse(text.toString().contains("Geheim"), text.toString()),
                () -> assertTrue(text.toString().contains("NumberFormatException"), text.toString()),
                () -> assertTrue(text.toString().contains("jahrgang") || text.toString().contains("Teilnehmer"),
                        text.toString()));
    }

    @ParameterizedTest
    @EnumSource
    void dieBisherigenMethodenLiefernWeiterhinNull(Inhalt inhalt) throws IOException {
        String fehlt = datei("fehlt.dat");
        String beschaedigt = beschaedigt("a.dat", inhalt.beispiel());

        for (String name : new String[] { fehlt, beschaedigt }) {
            assertNull(switch (inhalt) {
                case WETTKAMPF -> InputManager.ladeWettkampf(name);
                case KAMPFRICHTER -> InputManager.ladeKampfrichter(name);
                case REGELWERK -> InputManager.ladeAKs(name);
            });
        }
    }
}
