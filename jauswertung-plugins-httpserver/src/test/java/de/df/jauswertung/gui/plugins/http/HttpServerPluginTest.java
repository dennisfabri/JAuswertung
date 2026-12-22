package de.df.jauswertung.gui.plugins.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.net.ConnectException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.MockedStatic;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import de.df.jauswertung.gui.plugins.editor.MOptionenPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.Utils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;

@Timeout(value = 60, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class HttpServerPluginTest {

    private final CountDownLatch kopieAngefordert = new CountDownLatch(1);
    private volatile boolean unterbrechen;

    @Test
    void beendenAufDemEdtWartetNichtAufEineAnfrageDieDenEdtBraucht() throws Exception {
        int port = freierPort();
        SwingUtilities.invokeAndWait(() -> {
            HttpServerPlugin plugin = plugin(port);
            assertTrue(plugin.startUp());
            try (Socket _ = anfrage(port)) {
                assertTrue(kopieAngefordert.await(5, TimeUnit.SECONDS));

                long start = System.nanoTime();
                plugin.shutDown();
                Duration dauer = Duration.ofNanos(System.nanoTime() - start);

                assertTrue(dauer.toMillis() < 1000, "Beenden dauerte " + dauer);
                assertThrows(ConnectException.class, () -> new Socket("127.0.0.1", port).close());
            } catch (IOException | InterruptedException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    @Test
    void eineUnterbrocheneAnfrageIstKeinFehlerImProtokoll() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(HttpServerPlugin.class.getPackageName());
        ListAppender<ILoggingEvent> protokoll = new ListAppender<>();
        protokoll.start();
        logger.addAppender(protokoll);
        unterbrechen = true;
        int port = freierPort();
        HttpServerPlugin plugin = plugin(port);
        assertTrue(plugin.startUp());
        try (Socket socket = anfrage(port)) {
            warteAufVerbindungsende(socket);
        } finally {
            logger.detachAppender(protokoll);
            plugin.shutDown();
        }
        assertEquals(List.of(), protokoll.list.stream().filter(e -> e.getLevel() == Level.ERROR).toList());
    }

    @Test
    void dasBeendenIstKeinFehlerImProtokoll() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(HttpServerPlugin.class.getPackageName());
        ListAppender<ILoggingEvent> protokoll = new ListAppender<>();
        protokoll.start();
        logger.addAppender(protokoll);
        try {
            int port = freierPort();
            HttpServerPlugin plugin = plugin(port);
            assertTrue(plugin.startUp());
            List<Thread> annahme = Thread.getAllStackTraces().keySet().stream()
                    .filter(t -> t.getName().startsWith("HTTP-listener-" + port)).toList();
            assertFalse(annahme.isEmpty());

            plugin.shutDown();

            for (Thread thread : annahme) {
                thread.join();
            }
        } finally {
            logger.detachAppender(protokoll);
        }
        assertEquals(List.of(), protokoll.list.stream().filter(e -> e.getLevel() == Level.ERROR).toList());
    }

    @Test
    void einNeustartGelingtDirektNachBeantwortetenAnfragen() throws Exception {
        int port = freierPort();
        HttpServerPlugin plugin = plugin(port);
        try (MockedStatic<DialogUtils> _ = mockStatic(DialogUtils.class)) {
            assertTrue(plugin.startUp());
            // Only the side that closes first keeps the port busy, and "Connection: close" makes that the server.
            try (Socket socket = anfrage(port, "/robots.txt", "Connection: close\r\n")) {
                socket.getInputStream().readAllBytes();
            }
            plugin.shutDown();

            assertTrue(plugin.startUp());
        } finally {
            plugin.shutDown();
        }
    }

    private static void warteAufVerbindungsende(Socket socket) throws IOException {
        try {
            assertEquals(-1, socket.getInputStream().read());
        } catch (SocketException e) {
            assertEquals("Connection reset", e.getMessage());
        }
    }

    private static int freierPort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static Socket anfrage(int port) throws IOException {
        return anfrage(port, "/index.xml", "");
    }

    private static Socket anfrage(int port, String adresse, String kopfzeilen) throws IOException {
        Socket socket = new Socket("127.0.0.1", port);
        socket.getOutputStream().write(("GET " + adresse + " HTTP/1.1\r\nHost: 127.0.0.1:" + port + "\r\n" + kopfzeilen + "\r\n")
                .getBytes(StandardCharsets.US_ASCII));
        return socket;
    }

    private HttpServerPlugin plugin(int port) {
        SessionPlugin core = mock(SessionPlugin.class);
        doAnswer(_ -> {
            kopieAngefordert.countDown();
            if (unterbrechen) {
                Thread.currentThread().interrupt();
                return Optional.empty();
            }
            Optional<?> kopie = EDTUtils.executeOnEDTwithReturn(Optional::empty);
            return kopie == null ? Optional.empty() : kopie;
        }).when(core).copyWettkampf();
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), any());
        doReturn(mock(MOptionenPlugin.class)).when(controller).getPlugin(eq("de.df.jauswertung.options"), any());
        Preferences prefs = mock(Preferences.class);
        doReturn(ExportMode.Everything.value).when(prefs).getInt(eq("HttpServerExportMode"), anyInt());
        doReturn(port).when(prefs).getInt(eq("HttpServerPort"), anyInt());
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, CALLS_REAL_METHODS)) {
            utils.when(Utils::getPreferences).thenReturn(prefs);
            HttpServerPlugin plugin = new HttpServerPlugin();
            plugin.setController(controller, "uid");
            plugin.getExportMode();
            return plugin;
        }
    }
}
