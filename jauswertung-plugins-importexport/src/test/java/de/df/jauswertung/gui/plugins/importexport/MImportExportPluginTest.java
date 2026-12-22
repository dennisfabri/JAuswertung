package de.df.jauswertung.gui.plugins.importexport;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.prefs.Preferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.bugreport.BugreportPlugin;
import de.df.jauswertung.util.Utils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class MImportExportPluginTest {

    private final AWettkampf<?> kopie = mock(AWettkampf.class);
    private SessionPlugin core;
    private MImportExportPlugin plugin;

    @BeforeEach
    void vorbereiten() {
        core = mock(SessionPlugin.class);
        doReturn("test/a.wk").when(core).getFilename();
        doReturn(kopie).when(core).getWettkampf();
        doAnswer(_ -> EDTUtils.executeOnEDTwithReturn(() -> Optional.of(kopie))).when(core).kopiereWettkampf();
        doReturn(true).when(core).saveCopyAs(any(), any());
    }

    @AfterEach
    void aufraeumen() {
        plugin.shutDown();
    }

    private void starte(boolean automatischSpeichern) {
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), any());
        doReturn(mock(BugreportPlugin.class)).when(controller).getFeature(eq("de.df.jauswertung.bugreport"), any());
        Preferences prefs = mock(Preferences.class);
        doReturn(automatischSpeichern).when(prefs).getBoolean(eq("AutomaticSave"), anyBoolean());
        plugin = new MImportExportPlugin();
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, CALLS_REAL_METHODS)) {
            utils.when(Utils::getPreferences).thenReturn(prefs);
            plugin.setController(controller, "uid");
        }
    }

    @Test
    void speichertEineKopieNebenDerOffenenDatei() {
        starte(true);

        verify(core, timeout(5000)).saveCopyAs("test/a-autosave.wk", kopie);
    }

    @Test
    void ohneAutomatischesSpeichernEntstehtKeineKopie() {
        starte(false);

        verify(core, after(500).never()).kopiereWettkampf();
        verify(core, never()).saveCopyAs(any(), any());
    }
}
