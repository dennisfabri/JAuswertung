package de.df.jauswertung.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Hashtable;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.daten.misc.BugReport;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.util.Utils;
import de.df.jutils.io.AtomicFileWriter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class OutputManager {

    private OutputManager() {
    }

    public static synchronized boolean speichereAKs(String name, Regelwerk aks) {
        return AgeGroupIOUtils.speichereAKs(name, aks);
    }

    @SuppressWarnings("rawtypes")
    public static boolean speichereWettkampf(String name, AWettkampf wk) {
        if (name == null) {
            throw new NullPointerException();
        }
        if (wk == null) {
            throw new NullPointerException();
        }
        byte[] logo = (byte[]) wk.getProperty(PropertyConstants.LOGO);
        Hashtable<String, byte[]> data = null;
        if (logo != null) {
            wk = Utils.copy(wk);
            data = new Hashtable<String, byte[]>();
            data.put("logo.png", logo);
            wk.setProperty(PropertyConstants.LOGO, null);
        }
        return speichereObject(name, wk, data);
    }

    public static boolean speichereKampfrichter(String name, KampfrichterVerwaltung kv) {
        if (name == null) {
            throw new NullPointerException();
        }
        if (kv == null) {
            throw new NullPointerException();
        }
        return speichereObject(name, kv, null);
    }

    public static synchronized boolean speichereBugReport(String name, BugReport br) {
        return speichereObject(name, br, null);
    }

    public static synchronized boolean speichereObject(String name, Object o, Hashtable<String, byte[]> extdata) {
        try {
            AtomicFileWriter.write(Path.of(name), out -> schreibe(out, o, extdata));
            return true;
        } catch (IOException | RuntimeException e) {
            log.warn("Saving {} failed", name, e);
            return false;
        }
    }

    public static synchronized boolean speichereObject(OutputStream os, Object o) {
        return speichereObject(os, o, null);
    }

    public static synchronized boolean speichereObject(String name, Object o) {
        return speichereObject(name, o, null);
    }

    public static synchronized boolean speichereObject(OutputStream ostream, Object o,
            Hashtable<String, byte[]> extdata) {
        try {
            schreibe(ostream, o, extdata);
            ostream.close();
            return true;
        } catch (IOException | RuntimeException e) {
            log.warn("Saving to a stream failed", e);
            return false;
        }
    }

    private static void schreibe(OutputStream ostream, Object o, Hashtable<String, byte[]> extdata) throws IOException {
        ZipOutputStream zos = new ZipOutputStream(ostream);
        zos.putNextEntry(new ZipEntry("data.xml"));
        OutputStreamWriter osw = new OutputStreamWriter(zos, StandardCharsets.UTF_8);
        IOUtils.toXML(o, osw);
        osw.flush();
        if (extdata != null) {
            for (String key : extdata.keySet()) {
                zos.putNextEntry(new ZipEntry(key));
                zos.write(extdata.get(key));
            }
        }
        zos.finish();
    }
}