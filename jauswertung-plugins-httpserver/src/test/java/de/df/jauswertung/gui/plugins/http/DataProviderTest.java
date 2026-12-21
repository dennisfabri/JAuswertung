package de.df.jauswertung.gui.plugins.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.prefs.Preferences;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.message.BasicClassicHttpRequest;
import org.apache.hc.core5.http.message.BasicClassicHttpResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.plugins.core.AgegroupResultSelection;
import de.df.jauswertung.io.ExportManager;
import de.df.jauswertung.util.Utils;
import de.df.jauswertung.util.ergebnis.FormelILS;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class DataProviderTest {

    private static final String MELDUNGEN = "/export/CSV/" + ExportManager.NAMES[0] + ".csv";

    private CorePlugin core;
    private EinzelWettkampf wk;

    @BeforeEach
    void vorbereiten() {
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, ""));
        core = mock(CorePlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doAnswer(_ -> Optional.of(Utils.copy(wk))).when(core).kopiereWettkampf();
    }

    private DataProvider dataProvider(ExportMode modus) {
        Preferences prefs = mock(Preferences.class);
        doReturn(modus.value).when(prefs).getInt(any(), anyInt());
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, CALLS_REAL_METHODS)) {
            utils.when(Utils::getPreferences).thenReturn(prefs);
            return new DataProvider(core);
        }
    }

    @ParameterizedTest
    @EnumSource(ExportMode.class)
    void jederExportmodusLiestNurDieKopie(ExportMode modus) throws IOException {
        DataProvider dp = dataProvider(modus);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        assertTrue(dp.knowsFile(MELDUNGEN));
        dp.sendData(out, MELDUNGEN);

        assertTrue(out.size() > 0);
        verify(core, atLeastOnce()).kopiereWettkampf();
        verify(core, never()).getWettkampf();
    }

    @Test
    void ohneWettkampfdatenWirdNichtKopiert() throws IOException {
        DataProvider dp = dataProvider(ExportMode.Everything);

        assertFalse(dp.knowsFile("/empty.txt"));
        assertTrue(dp.knowsFile("/index.html"));
        dp.sendData(new ByteArrayOutputStream(), "/favicon.ico");

        verify(core, never()).kopiereWettkampf();
        verify(core, never()).getWettkampf();
    }

    @Test
    void ergebnisseAlsGrafikenSindEineUnbekannteUrl() throws Exception {
        DPRequestHandler handler = new DPRequestHandler(dataProvider(ExportMode.Everything));
        ClassicHttpResponse antwort = new BasicClassicHttpResponse(HttpStatus.SC_OK);

        handler.handle(new BasicClassicHttpRequest("GET", "/images-0800x0600.zip"), antwort, null);

        assertEquals(HttpStatus.SC_NOT_FOUND, antwort.getCode());
    }

    @Test
    void derIndexVerweistNichtAufGrafiken() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        dataProvider(ExportMode.Everything).sendData(out, "/index.xml");

        String index = out.toString(StandardCharsets.UTF_8);
        assertTrue(index.contains("agegroup"), index);
        assertFalse(index.contains("graphics"), index);
    }

    @Test
    void eineWartendeAnfrageHaeltKeineSperreUndWirdNachDerAenderungBeantwortet() throws Exception {
        DataProvider dp = dataProvider(ExportMode.Everything);
        CountDownLatch angefordert = new CountDownLatch(3);
        CountDownLatch geaendert = new CountDownLatch(1);
        doAnswer(_ -> {
            angefordert.countDown();
            return geaendert.getCount() > 0 ? Optional.empty() : Optional.of(Utils.copy(wk));
        }).when(core).kopiereWettkampf();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        CompletableFuture<Void> anfrage = CompletableFuture.runAsync(() -> sende(dp, out));
        assertTrue(angefordert.await(5, TimeUnit.SECONDS));
        CompletableFuture.runAsync(() -> dp.setSelection(new AgegroupResultSelection[0])).get(1, TimeUnit.SECONDS);
        assertThrows(TimeoutException.class, () -> anfrage.get(100, TimeUnit.MILLISECONDS));

        geaendert.countDown();
        anfrage.get();
        assertTrue(out.size() > 0);
    }

    private static void sende(DataProvider dp, ByteArrayOutputStream out) {
        try {
            dp.sendData(out, MELDUNGEN);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
