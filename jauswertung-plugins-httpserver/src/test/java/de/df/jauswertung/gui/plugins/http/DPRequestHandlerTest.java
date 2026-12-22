package de.df.jauswertung.gui.plugins.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.prefs.Preferences;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.MethodNotSupportedException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.message.BasicClassicHttpRequest;
import org.apache.hc.core5.http.message.BasicClassicHttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxy;
import ch.qos.logback.core.read.ListAppender;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.io.ExportManager;
import de.df.jauswertung.io.ImportExportTypes;
import de.df.jauswertung.io.XmlExporter;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jauswertung.util.Utils;
import de.df.jauswertung.util.ergebnis.FormelILS;

class DPRequestHandlerTest {

    private static final String MELDUNGEN = "/export/CSV/" + ExportManager.NAMES[0] + ".csv";
    private static final String FEHLERTEXT = "Die Seite konnte nicht erstellt werden. Bitte versuchen Sie es erneut.";
    private static final RuntimeException FEHLER = new IllegalStateException("Technische Einzelheit");

    private static final class NichtSchreibbar implements Serializable {

        private void writeObject(ObjectOutputStream out) throws IOException {
            throw new IOException("Technische Einzelheit");
        }
    }

    private final Logger logger = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
    private final ListAppender<ILoggingEvent> protokoll = new ListAppender<>();

    private SessionPlugin core;
    private EinzelWettkampf wk;
    private DPRequestHandler handler;

    @BeforeEach
    void vorbereiten() {
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, ""));
        core = mock(SessionPlugin.class);
        doReturn(Optional.of(wk)).when(core).kopiereWettkampf();
        handler = createHandler(ExportMode.Everything);
        protokoll.start();
        logger.addAppender(protokoll);
    }

    private DPRequestHandler createHandler(ExportMode modus) {
        Preferences prefs = mock(Preferences.class);
        doReturn(modus.value).when(prefs).getInt(any(), anyInt());
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, CALLS_REAL_METHODS)) {
            utils.when(Utils::getPreferences).thenReturn(prefs);
            return new DPRequestHandler(new DataProvider(core));
        }
    }

    @AfterEach
    void aufraeumen() {
        logger.detachAppender(protokoll);
    }

    @Test
    void eineFehlgeschlageneSeiteWirdMitStatus500BeantwortetUndEinmalProtokolliert() throws Exception {
        ClassicHttpResponse antwort;
        try (MockedStatic<XmlExporter> exporter = mockStatic(XmlExporter.class)) {
            exporter.when(() -> XmlExporter.generateIndex(any())).thenThrow(FEHLER);

            antwort = rufeAb("/index.html");
        }

        pruefeFehlerseite(antwort);
        assertSame(FEHLER, ursache(einzigerStacktrace()));
        assertEquals(1, warnungen().size());
    }

    @Test
    void einExportMitExceptionWirdMitStatus500BeantwortetUndEinmalProtokolliert() throws Exception {
        ClassicHttpResponse antwort;
        try (MockedStatic<ExportManager> exporte = mockStatic(ExportManager.class, CALLS_REAL_METHODS)) {
            exporte.when(() -> ExportManager.export(any(String.class), any(), any(), any(), any())).thenThrow(FEHLER);

            antwort = rufeAb(MELDUNGEN);
        }

        pruefeFehlerseite(antwort);
        assertSame(FEHLER, ursache(einzigerStacktrace()));
        assertEquals(1, warnungen().size());
    }

    @Test
    void einGescheiterterExportWirdMitStatus500BeantwortetUndMitAdresseProtokolliert() throws Exception {
        ClassicHttpResponse antwort;
        try (MockedStatic<ExportManager> exporte = mockStatic(ExportManager.class, CALLS_REAL_METHODS)) {
            exporte.when(() -> ExportManager.export(any(String.class), any(), any(), any(), any())).thenReturn(false);

            antwort = rufeAb(MELDUNGEN);
        }

        pruefeFehlerseite(antwort);
        assertEquals(1, warnungen().size());
        assertTrue(warnungen().getFirst().getFormattedMessage().contains(MELDUNGEN));
    }

    @Test
    void eineNichtSchreibbareWettkampfdateiWirdMitStatus500BeantwortetUndEinmalMitStacktraceProtokolliert()
            throws Exception {
        wk.setProperty("nichtSchreibbar", new NichtSchreibbar());

        ClassicHttpResponse antwort = rufeAb("/wettkampf.wk");

        pruefeFehlerseite(antwort);
        assertEquals("Technische Einzelheit", ursache(einzigerStacktrace()).getMessage());
    }

    @Test
    void eineUnerwarteteRuntimeExceptionWirdMitStatus500BeantwortetUndEinmalProtokolliert() throws Exception {
        ClassicHttpResponse antwort;
        try (MockedStatic<XmlExporter> exporter = mockStatic(XmlExporter.class)) {
            exporter.when(() -> XmlExporter.generateGesamtwertungResults(any())).thenThrow(FEHLER);

            antwort = rufeAb("/groupevaluation.html");
        }

        pruefeFehlerseite(antwort);
        assertSame(FEHLER, einzigerStacktrace());
        assertEquals(1, warnungen().size());
    }

    @Test
    void eineUnbekannteAdresseWirdMitDeutscherSeiteBeantwortet() throws Exception {
        ClassicHttpResponse antwort = rufeAb("/gibtEsNicht.html");

        assertEquals(HttpStatus.SC_NOT_FOUND, antwort.getCode());
        String seite = pruefeHtml(antwort);
        assertTrue(seite.contains("Die Seite wurde nicht gefunden."), seite);
        assertFalse(seite.contains("gibtEsNicht"), seite);
    }

    @ParameterizedTest
    @ValueSource(strings = { "/export/CSV/ohneEndung", "/export/CSV/unbekannt.csv", "/export/CSV/%zz.csv", "/export/%/Meldungen.csv",
            "/export/CSV", "/male99.html",
            "/male-1.html", "/female.html", "/maleX.html" })
    void eineAdresseOhneInhaltWirdNichtGefundenUndIstKeinFehlerImProtokoll(String adresse) throws Exception {
        assertEquals(HttpStatus.SC_NOT_FOUND, rufeAb(adresse).getCode());

        assertEquals(List.of(), warnungen());
    }

    @ParameterizedTest
    @EnumSource(ImportExportTypes.class)
    void derVerweisAufEinenExportFuehrtZumExport(ImportExportTypes typ) throws Exception {
        String name = URLEncoder.encode(ExportManager.NAMES[typ.getValue()], StandardCharsets.UTF_8);
        try (MockedStatic<ExportManager> exporte = mockStatic(ExportManager.class, CALLS_REAL_METHODS)) {
            exporte.when(() -> ExportManager.isSupported("Microsoft Excel", typ)).thenReturn(true);
            exporte.when(() -> ExportManager.isEnabled(any(), eq(typ))).thenReturn(true);
            exporte.when(() -> ExportManager.export(eq("Microsoft Excel"), any(), eq(typ), any(), any()))
                    .thenReturn(true);

            assertEquals(HttpStatus.SC_OK, rufeAb("/export/Microsoft+Excel/" + name + ".xlsx").getCode());
        }
    }

    @Test
    void einNachDemFilternLeererExportWirdNichtGefunden() throws Exception {
        ClassicHttpResponse antwort;
        try (MockedStatic<CompetitionUtils> filter = mockStatic(CompetitionUtils.class, CALLS_REAL_METHODS)) {
            filter.when(() -> CompetitionUtils.createCompetitionWithCompleteDisciplines(any()))
                    .thenReturn(new EinzelWettkampf(wk.getRegelwerk(), new Strafen()));
            handler = createHandler(ExportMode.Completed);

            antwort = rufeAb(MELDUNGEN);
        }

        assertEquals(HttpStatus.SC_NOT_FOUND, antwort.getCode());
        assertEquals(List.of(), warnungen());
    }

    @Test
    void eineUnterbrocheneAnfrageIstKeinFehlerImProtokoll() {
        doReturn(Optional.empty()).when(core).kopiereWettkampf();
        Thread.currentThread().interrupt();
        try {
            assertThrows(InterruptedIOException.class, () -> rufeAb("/index.html"));
        } finally {
            Thread.interrupted();
        }

        assertEquals(List.of(), warnungen());
    }

    @Test
    void eineNichtUnterstuetzteMethodeBleibtEineMethodNotSupportedException() {
        assertThrows(MethodNotSupportedException.class, () -> handler.handle(
                new BasicClassicHttpRequest("DELETE", "/index.html"), new BasicClassicHttpResponse(200), null));
    }

    private ClassicHttpResponse rufeAb(String adresse) throws Exception {
        ClassicHttpResponse antwort = new BasicClassicHttpResponse(HttpStatus.SC_OK);
        handler.handle(new BasicClassicHttpRequest("GET", adresse), antwort, null);
        return antwort;
    }

    private static void pruefeFehlerseite(ClassicHttpResponse antwort) throws Exception {
        assertEquals(HttpStatus.SC_INTERNAL_SERVER_ERROR, antwort.getCode());
        String seite = pruefeHtml(antwort);
        assertTrue(seite.contains(FEHLERTEXT), seite);
        assertFalse(seite.contains("Technische Einzelheit"), seite);
        assertFalse(seite.contains("/export"), seite);
    }

    private static String pruefeHtml(ClassicHttpResponse antwort) throws Exception {
        ContentType typ = ContentType.parse(antwort.getEntity().getContentType());
        assertEquals("text/html", typ.getMimeType());
        assertEquals(StandardCharsets.UTF_8, typ.getCharset());
        return EntityUtils.toString(antwort.getEntity());
    }

    private List<ILoggingEvent> warnungen() {
        return protokoll.list.stream().filter(e -> e.getLevel().isGreaterOrEqual(Level.WARN)).toList();
    }

    private Throwable einzigerStacktrace() {
        List<ILoggingEvent> mitStacktrace = protokoll.list.stream().filter(e -> e.getThrowableProxy() != null).toList();
        assertEquals(1, mitStacktrace.size());
        return ((ThrowableProxy) mitStacktrace.getFirst().getThrowableProxy()).getThrowable();
    }

    private static Throwable ursache(Throwable t) {
        return t.getCause() == null ? t : ursache(t.getCause());
    }
}
