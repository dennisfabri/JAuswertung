package de.df.jauswertung.gui.plugins.http;

import static de.df.jauswertung.io.ExportManager.NAMES;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import org.w3c.dom.Document;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.core.AgegroupResultSelection;
import de.df.jauswertung.gui.plugins.core.ResultSelectionUtils;
import de.df.jauswertung.io.ExportManager;
import de.df.jauswertung.io.ImportExportTypes;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.XmlExporter;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jauswertung.util.Utils;
import de.df.jutils.io.Transform;

class DataProvider {

    private static final long WARTEZEIT = 100;
    private static final Pattern ERGEBNISSE = Pattern.compile("/(female|male)(\\d{1,4})\\.html");

    /**
     * Requests are answered one after the other. The EDT must never take this lock: an export may wait for the EDT.
     */
    private final Object exportSperre = new Object();

    private SessionPlugin core = null;
    private ExportMode mode;
    private AgegroupResultSelection[] selection = new AgegroupResultSelection[0];

    public synchronized void setSelection(AgegroupResultSelection[] selection) {
        this.selection = selection;
    }

    private synchronized AgegroupResultSelection[] getSelection() {
        return selection;
    }

    synchronized ExportMode getExportMode() {
        return mode;
    }

    synchronized void setExportMode(ExportMode e) {
        mode = e;
        Utils.getPreferences().putInt("HttpServerExportMode", e.value);
    }

    public DataProvider(SessionPlugin c) {
        if (c == null) {
            throw new NullPointerException();
        }
        core = c;
        int value = Utils.getPreferences().getInt("HttpServerExportMode", ExportMode.Everything.value);
        mode = ExportMode.Everything;
        for (ExportMode m : ExportMode.values()) {
            if (m.value == value) {
                mode = m;
                break;
            }
        }
    }

    private AWettkampf<ASchwimmer> kopiereWettkampf() throws IOException {
        try {
            Optional<AWettkampf<ASchwimmer>> kopie = core.kopiereWettkampf();
            while (kopie.isEmpty()) {
                Thread.sleep(WARTEZEIT);
                kopie = core.kopiereWettkampf();
            }
            return kopie.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while waiting for a copy of the competition");
        }
    }

    private static ImportExportTypes getTypeByPrefix(String prefix) {
        ImportExportTypes type = null;
        for (int x = 0; x < NAMES.length; x++) {
            if (prefix.equals(NAMES[x])) {
                type = ImportExportTypes.getByValue(x);
                break;
            }
        }
        return type;
    }

    public void sendData(OutputStream out, String name) throws IOException {
        if (name.equals("/favicon.ico") || name.equals("/global/layout/access/style/style.css")
                || name.equals("/style/custom.css")
                || name.equals("/robots.txt") || name.equals("empty.txt")) {
            return;
        }

        AWettkampf<ASchwimmer> kopie = kopiereWettkampf();
        synchronized (exportSperre) {
            sendData(out, name, switch (getExportMode()) {
            case Everything -> kopie;
            case Completed -> CompetitionUtils.createCompetitionWithCompleteDisciplines(kopie);
            case Filtered -> ResultSelectionUtils.getResultWettkampf(kopie, getSelection());
            });
        }
    }

    private static void sendData(OutputStream out, String name, AWettkampf<?> wk) throws IOException {
        if (name.equals("/wettkampf.wk")) {
            createWettkampfData(out, wk);
            return;
        }

        if (name.startsWith("/export/")) {
            name = name.substring("/export/".length());

            String[] path = name.split("/");
            int index = path.length < 2 ? -1 : path[1].lastIndexOf(".");
            if (index < 0) {
                throw new SeiteNichtGefundenException(name);
            }
            String format = dekodiere(path[0]);
            ImportExportTypes type = getTypeByPrefix(dekodiere(path[1].substring(0, index)));
            if (type == null || !ExportManager.isSupported(format, type) || !ExportManager.isEnabled(wk, type)) {
                throw new SeiteNichtGefundenException(name);
            }
            createExportData(out, wk, type, format);
            return;
        }

        if (name.equals("/index.html") || name.equals("/")) {
            createIndexData(out, wk);
            return;
        }
        if (name.equals("/index.xml")) {
            createIndexXMLData(out, wk);
            return;
        }

        if (name.equals("/results.html")) {
            createResultsIndexData(out, wk);
            return;
        }
        Matcher ergebnisse = ERGEBNISSE.matcher(name);
        if (ergebnisse.matches()) {
            int altersklasse = Integer.parseInt(ergebnisse.group(2));
            if (altersklasse >= wk.getRegelwerk().size()) {
                throw new SeiteNichtGefundenException(name);
            }
            createResultsData(out, wk, altersklasse, ergebnisse.group(1).equals("male"));
            return;
        }
        if (name.equals("/groupevaluation.html")) {
            getGroupEvaluationData(out, wk);
            return;
        }

        throw new SeiteNichtGefundenException(name);
    }

    private static String dekodiere(String teil) throws SeiteNichtGefundenException {
        try {
            return URLDecoder.decode(teil, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new SeiteNichtGefundenException(teil);
        }
    }

    @SuppressWarnings({})
    private static void createIndexXMLData(OutputStream out, AWettkampf<?> wk) throws IOException {
        try {
            Document doc = XmlExporter.generateIndex(wk);
            if (doc == null) {
                throw new NullPointerException();
            }
            Transform.transformDocument2XML(out, null, doc);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    @SuppressWarnings({})
    private static void createIndexData(OutputStream out, AWettkampf<?> wk) throws IOException {
        try {
            Document doc = XmlExporter.generateIndex(wk);
            if (doc == null) {
                throw new NullPointerException();
            }
            Transform.writeHtmlDocument(out, "xsl/index.xsl", doc);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    @SuppressWarnings({})
    private static void createResultsIndexData(OutputStream out, AWettkampf<?> wk) throws IOException {
        try {
            Document doc = XmlExporter.generateZipIndex(wk);
            if (doc == null) {
                throw new NullPointerException();
            }
            Transform.writeHtmlDocument(out, "xsl/multiindex.xsl", doc);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    @SuppressWarnings({})
    private static void createResultsData(OutputStream out, AWettkampf<?> wk, int altersklasse, boolean male)
            throws IOException {
        try {
            Document doc = XmlExporter.generateResults(wk, altersklasse, male);
            if (doc == null) {
                throw new NullPointerException();
            }
            Transform.writeHtmlDocument(out, "xsl/results.xsl", doc);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    @SuppressWarnings({})
    private static void getGroupEvaluationData(OutputStream out, AWettkampf<?> wk) throws IOException {
        try {
            Document doc = XmlExporter.generateGesamtwertungResults(wk);
            if (doc == null) {
                throw new NullPointerException();
            }
            Transform.writeHtmlDocument(out, "xsl/results.xsl", doc);
        } catch (TransformerException | ParserConfigurationException te) {
            throw new IOException(te.getMessage(), te);
        }
    }

    @SuppressWarnings({})
    private static void createExportData(OutputStream out, AWettkampf<?> wk, ImportExportTypes x, String format)
            throws IOException {
        boolean result;
        try {
            result = ExportManager.export(format, out, x, wk, null);
        } catch (Exception e) {
            throw new IOException("Export failed", e);
        }
        if (!result) {
            throw new BereitsProtokollierterFehlerException("Export failed");
        }
    }

    @SuppressWarnings("rawtypes")
    private static void createWettkampfData(OutputStream out, AWettkampf wk) throws IOException {
        if (!OutputManager.speichereObject(out, wk)) {
            throw new BereitsProtokollierterFehlerException("The competition could not be written");
        }
    }
}