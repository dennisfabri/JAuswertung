package de.df.jauswertung.gui.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxy;
import ch.qos.logback.core.read.ListAppender;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.AFilePlugin.SaveActions;
import de.df.jauswertung.gui.util.FileLoadErrorText;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.IRemoteActionListener;
import de.df.jutils.plugin.RemoteAction;

class AFilePluginTest {

    private static final class Dateimenue extends AFilePlugin<SessionPlugin> {

        private Dateimenue() {
            super("core", new SimpleFileFilter("Wettkampf", "wk"), "Competition", "AFilePluginTest", null);
        }
    }

    static List<FileLoadException> fehler() {
        return List.of(FileLoadException.notFound("a.wk", null), FileLoadException.noAccess("a.wk", null),
                FileLoadException.alreadyOpen("a.wk"), FileLoadException.wrongContent("a.wk", AWettkampf.class),
                FileLoadException.unreadable("a.wk", null));
    }

    @ParameterizedTest
    @MethodSource("fehler")
    void einFehlgeschlagenesOeffnenNenntDenGrundUndProtokolliertIhnEinmal(FileLoadException fehler) throws Exception {
        SessionPlugin core = mock(SessionPlugin.class);
        doThrow(fehler).when(core).load("a.wk");
        IPluginManager controller = mock(IPluginManager.class);
        when(controller.getFeature("core", "uid")).thenReturn(core);
        when(controller.acceptWarning()).thenReturn(true);
        new Dateimenue().setController(controller, "uid");
        ArgumentCaptor<IRemoteActionListener> listener = ArgumentCaptor.forClass(IRemoteActionListener.class);
        verify(controller).addRemoteActionListener(listener.capture());
        Logger logger = (Logger) LoggerFactory.getLogger(AFilePlugin.class);
        ListAppender<ILoggingEvent> protokoll = new ListAppender<>();
        protokoll.start();
        logger.addAppender(protokoll);

        try (MockedStatic<DialogUtils> dialoge = mockStatic(DialogUtils.class)) {
            listener.getValue().remoteAction(new RemoteAction("open", "a.wk"));

            dialoge.verify(() -> DialogUtils.warn(any(),
                    eq("Die Datei \"a.wk\" konnte nicht geöffnet werden"),
                    eq(FileLoadErrorText.describe(fehler))));
        } finally {
            logger.detachAppender(protokoll);
        }

        assertEquals(1, protokoll.list.size());
        assertSame(fehler, ((ThrowableProxy) protokoll.list.getFirst().getThrowableProxy()).getThrowable());
    }

    @Test
    void ohneDateinameSpeichertDerKnopfUnterNeuemNamen() {
        assertEquals(new SaveActions(false, true, true), AFilePlugin.saveActions(false, false));
    }

    @Test
    void ohneDateinameMitAenderungen() {
        assertEquals(new SaveActions(false, true, true), AFilePlugin.saveActions(true, false));
    }

    @Test
    void mitDateinameUndAenderungen() {
        assertEquals(new SaveActions(true, true, true), AFilePlugin.saveActions(true, true));
    }

    @Test
    void mitDateinameOhneAenderungen() {
        assertEquals(new SaveActions(false, true, false), AFilePlugin.saveActions(false, true));
    }
}
