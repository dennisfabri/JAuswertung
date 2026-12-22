package de.df.jauswertung.gui.plugins.file;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.prefs.Preferences;
import java.util.regex.Pattern;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.editor.MOptionenPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.Utils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class OBackupPluginTest {

    @TempDir
    Path verzeichnis;

    private final AWettkampf<?> kopie = mock(AWettkampf.class);
    private SessionPlugin core;
    private OBackupPlugin plugin;

    @BeforeEach
    void vorbereiten() {
        core = mock(SessionPlugin.class);
        doReturn(kopie).when(core).getWettkampf();
        doAnswer(_ -> EDTUtils.executeOnEDTwithReturn(() -> Optional.of(kopie))).when(core).copyWettkampf();
        doReturn(true).when(core).saveCopyAs(any(), any());
    }

    private void starte() {
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), any());
        doReturn(mock(MOptionenPlugin.class)).when(controller).getFeature(eq("de.df.jauswertung.options"), any());
        Preferences prefs = mock(Preferences.class);
        doReturn(true).when(prefs).getBoolean(eq("BackupEnabled"), anyBoolean());
        doReturn(verzeichnis.toString()).when(prefs).get(eq("BackupDirectory"), anyString());
        doReturn(5).when(prefs).getInt(eq("BackupIntervall"), anyInt());
        plugin = new OBackupPlugin();
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, CALLS_REAL_METHODS)) {
            utils.when(Utils::getPreferences).thenReturn(prefs);
            plugin.setController(controller, "uid");
        }
    }

    @Test
    void sichertEineKopieImBackupverzeichnis() {
        starte();

        verify(core, timeout(5000)).saveCopyAs(
                matches(Pattern.quote(verzeichnis + File.separator + "backup-") + ".*\\.wk"), eq(kopie));
        plugin.shutDown();
    }

    @Test
    void beendenAufDemEdtHaengtNichtWennDieSicherungAufDenEdtWartet() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            starte();
            beendeNachdemDieSicherungBegonnenHat();
        });

        EDTUtils.waitOnEDT();
        verify(core, never()).saveCopyAs(any(), any());
    }

    private void beendeNachdemDieSicherungBegonnenHat() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        plugin.shutDown();
    }
}
