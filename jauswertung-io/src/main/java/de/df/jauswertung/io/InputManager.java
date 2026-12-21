package de.df.jauswertung.io;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.daten.misc.BugReport;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.Utils;
import lombok.extern.slf4j.Slf4j;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.io.exception.FileLoadException.Reason;
import de.df.jauswertung.io.exception.UnreadableFileContentException;

import java.io.*;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Slf4j
public final class InputManager {

    private static final String LOGO_FILENAME = "logo.png";

    private InputManager() {
        // Hide constructor
    }

    public static Strafen ladeStrafen(String name, boolean einzel) {
        if (name == null) {
            name = AgeGroupIOUtils.getDefaultAKsName();
        }
        if (name.endsWith(".ake") || name.endsWith(".rwe") || name.endsWith(".akm") || name.endsWith(".rwm")) {
            name = name.substring(0, name.length() - 4);
        }

        String file = name;
        Strafen s = ladeStrafenIntern(file, einzel);

        if (s == null) {
            file = name.substring(name.lastIndexOf(File.separator) + 1);
            s = ladeStrafenIntern(file, einzel);
        }
        if (s == null) {
            file = name.substring(name.lastIndexOf("/") + 1);
            s = ladeStrafenIntern(file, einzel);
        }
        if (s == null) {
            if (name.lastIndexOf("'") > 0) {
                file = name.substring(0, name.lastIndexOf("'"));
                s = ladeStrafenIntern(file, einzel);
            }
        }
        if (s == null) {
            return ladeStrafenIntern("default", einzel);
        }
        return s;
    }

    private static Strafen ladeStrafenIntern(String absolute, boolean einzel) {
        Strafen s = (Strafen) ladeObject("penalties" + File.separator + absolute + (einzel ? "e" : "m") + ".def");
        if (s == null) {
            s = (Strafen) ladeObject("penalties" + File.separator + absolute + ".def");
        }
        if (s == null) {
            s = (Strafen) ladeObject(absolute + (einzel ? "e" : "m") + ".def");
        }
        if (s == null) {
            s = (Strafen) ladeObject(absolute + ".def");
        }
        return s;
    }

    public static synchronized Regelwerk ladeAKs(String name) {
        return AgeGroupIOUtils.ladeAKs(name);
    }

    @SuppressWarnings("rawtypes")
    public static AWettkampf ladeWettkampf(String name) {
        Hashtable<String, Object> data = ladeObjekte(name);
        if (data == null) {
            return null;
        }
        AWettkampf wk = (AWettkampf) data.get("data.xml");
        if (data.get(LOGO_FILENAME) instanceof byte[]) {
            wk.setProperty(PropertyConstants.LOGO, data.get(LOGO_FILENAME));
        }
        return wk;
    }

    @SuppressWarnings("rawtypes")
    public static AWettkampf ladeWettkampf(byte[] daten) {
        Hashtable<String, Object> data = ladeObjekte(daten);
        if (data == null) {
            return null;
        }
        AWettkampf wk = (AWettkampf) data.get("data.xml");
        if (data.get(LOGO_FILENAME) instanceof byte[]) {
            wk.setProperty(PropertyConstants.LOGO, data.get(LOGO_FILENAME));
        }
        return wk;
    }

    public static KampfrichterVerwaltung ladeKampfrichter(String name) {
        Object o = ladeObject(name);
        if (o == null) {
            o = ladeObject("referees/" + name);
        }
        if (o == null) {
            if (!name.toLowerCase().endsWith(".kr")) {
                o = ladeKampfrichter(name + ".kr");
            }
        }
        return (KampfrichterVerwaltung) o;
    }

    public static synchronized <T> T oeffne(String name, Class<T> typ) throws FileLoadException {
        return leseErsteLesbare(varianten(name), (datei, is) -> pruefe(datei, leseObjekt(datei, is, typ), typ));
    }

    @SuppressWarnings("rawtypes")
    public static synchronized AWettkampf oeffneWettkampf(String name) throws FileLoadException {
        return leseErsteLesbare(varianten(name), (datei, is) -> {
            Hashtable<String, Object> data = leseEintraege(is);
            if (data.isEmpty()) {
                throw new IOException("Not a zip archive");
            }
            AWettkampf wk = pruefe(datei, data.get("data.xml"), AWettkampf.class);
            uebernehmeLogo(wk, data);
            return wk;
        });
    }

    public static synchronized KampfrichterVerwaltung oeffneKampfrichter(String name) throws FileLoadException {
        List<String> namen = new ArrayList<>(varianten(name));
        namen.addAll(varianten("referees/" + name));
        if (!name.toLowerCase().endsWith(".kr")) {
            namen.addAll(varianten(name + ".kr"));
            namen.addAll(varianten("referees/" + name + ".kr"));
        }
        return leseErsteLesbare(namen,
                (datei, is) -> pruefe(datei, leseObjekt(datei, is, KampfrichterVerwaltung.class),
                        KampfrichterVerwaltung.class));
    }

    private static List<String> varianten(String name) throws FileLoadException {
        if (name == null) {
            throw FileLoadException.notFound(null, null);
        }
        return List.of(name, Utils.getUserDir() + name);
    }

    @FunctionalInterface
    private interface Leser<T> {
        T lese(String datei, InputStream is) throws IOException, FileLoadException;
    }

    /**
     * @throws FileLoadException the failure of the first file that exists, because that is the one the name stands for
     */
    private static <T> T leseErsteLesbare(List<String> dateien, Leser<T> leser) throws FileLoadException {
        FileLoadException fehler = null;
        for (String datei : dateien) {
            try {
                return lese(datei, leser);
            } catch (FileLoadException e) {
                if (fehler == null
                        || (fehler.getReason() == Reason.NOT_FOUND && e.getReason() != Reason.NOT_FOUND)) {
                    fehler = e;
                }
            }
        }
        throw fehler;
    }

    private static <T> T lese(String datei, Leser<T> leser) throws FileLoadException {
        try (InputStream is = new FileInputStream(datei)) {
            return leser.lese(datei, is);
        } catch (FileNotFoundException e) {
            throw existiert(datei) ? FileLoadException.noAccess(datei, e) : FileLoadException.notFound(datei, e);
        } catch (IOException | RuntimeException e) {
            throw FileLoadException.unreadable(datei, e);
        }
    }

    private static boolean existiert(String datei) {
        try {
            Files.readAttributes(Path.of(datei), BasicFileAttributes.class);
            return true;
        } catch (AccessDeniedException e) {
            return true;
        } catch (IOException | InvalidPathException e) {
            return false;
        }
    }

    private static <T> T pruefe(String datei, Object inhalt, Class<T> typ) throws FileLoadException {
        if (!typ.isInstance(inhalt)) {
            throw FileLoadException.wrongContent(datei, typ);
        }
        return typ.cast(inhalt);
    }

    private static Object leseObjekt(String datei, InputStream is, Class<?> typ) throws IOException, FileLoadException {
        byte[] daten = is.readAllBytes();
        ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(daten));
        ZipEntry ze = zis.getNextEntry();
        if (ze != null && !ze.getName().equals("data.xml")) {
            throw FileLoadException.wrongContent(datei, typ);
        }
        Object o = IOUtils.fromXML(ze == null ? new ByteArrayInputStream(daten) : zis);
        if (o == null) {
            throw new IOException("No object in the file");
        }
        return o;
    }

    @SuppressWarnings("rawtypes")
    private static void uebernehmeLogo(AWettkampf wk, Hashtable<String, Object> data) {
        if (data.get(LOGO_FILENAME) instanceof byte[]) {
            wk.setProperty(PropertyConstants.LOGO, data.get(LOGO_FILENAME));
        }
    }

    public static synchronized BugReport ladeBugReport(String name) {
        return (BugReport) ladeObject(name);
    }

    public static synchronized Object ladeObject(String name) {
        log.debug("Opening file {}", name);
        try {
            return oeffne(name, Object.class);
        } catch (FileLoadException e) {
            protokolliere(name, e);
            return null;
        }
    }

    public static synchronized Hashtable<String, Object> ladeObjekte(String name) {
        try {
            Hashtable<String, Object> data = leseErsteLesbare(varianten(name), (_, is) -> leseEintraege(is));
            return data.isEmpty() ? null : data;
        } catch (FileLoadException e) {
            protokolliere(name, e);
            return null;
        }
    }

    private static void protokolliere(String name, FileLoadException e) {
        if (e.getReason() == Reason.UNREADABLE) {
            log.error("Cannot read the content of {}", name, e);
        }
    }

    public static synchronized Hashtable<String, Object> ladeObjekte(byte[] data) {
        try {
            // Try to read XML-Data from Zip-File
            ByteArrayInputStream zf = new ByteArrayInputStream(data);
            Hashtable<String, Object> o = ladeObjekte(zf);
            zf.close();
            return o;
        } catch (Exception ef) {
        }
        return null;
    }

    public static synchronized Object ladeObject(InputStream is) {
        try {
            // Try to read XML-Data from Zip-File
            ZipInputStream zis = new ZipInputStream(is);
            ZipEntry ze = zis.getNextEntry();
            if ((ze != null) && (!ze.getName().equals("data.xml"))) {
                return null;
            }
            return IOUtils.fromXML(zis);
        } catch (UnreadableFileContentException ef) {
            log.error("Cannot read the content of the zipped file", ef);
            return null;
        } catch (Exception ef) {
            return null;
        }
    }

    public static synchronized Hashtable<String, Object> ladeObjekte(InputStream is) {
        try {
            Hashtable<String, Object> result = leseEintraege(is);
            return result.isEmpty() ? null : result;
        } catch (UnreadableFileContentException ef) {
            log.error("Cannot read an entry of the zip archive", ef);
            return null;
        } catch (Exception ef) {
            log.error("Could not read the objects from the zip archive", ef);
            return null;
        }
    }

    private static Hashtable<String, Object> leseEintraege(InputStream is) throws IOException {
        Hashtable<String, Object> result = new Hashtable<>();
        ZipInputStream zis = new ZipInputStream(is);
        ZipEntry ze = zis.getNextEntry();
        while (ze != null) {
            String name = ze.getName();
            if (name.equals("data.xml")) {
                Object o = IOUtils.fromXML(zis);
                if (o == null) {
                    throw new IOException("No object in the entry " + name);
                }
                result.put(name, o);
            } else {
                result.put(name, zis.readAllBytes());
            }
            ze = zis.getNextEntry();
        }
        return result;
    }
}
