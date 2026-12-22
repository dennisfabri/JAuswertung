package de.df.jauswertung.gui.plugins.upload;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jutils.plugin.IPluginManager;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class MUploadPluginTest {

    private final SessionPlugin core = mock(SessionPlugin.class);
    private MUploadPlugin plugin;

    @BeforeEach
    void vorbereiten() throws Exception {
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), any());
        SwingUtilities.invokeAndWait(() -> {
            plugin = new MUploadPlugin();
            plugin.setController(controller, "uid");
        });
    }

    @Test
    void ohneAktivenUploadWirdNichtKopiert() throws Exception {
        plugin.upload();

        verify(core, never()).kopiereWettkampf();
    }

    @Test
    void versuchtEsErneutWennGeradeKeineKopieMoeglichIst() throws Exception {
        SwingUtilities.invokeAndWait(() -> ((AbstractButton) plugin.getQuickButtons()[0].getButtons()[0]).doClick());
        AWettkampf<?> kopie = mock(AWettkampf.class);
        doReturn("").when(kopie).getStringProperty(any(), any());
        doReturn(Optional.empty()).doReturn(Optional.of(kopie)).when(core).kopiereWettkampf();

        plugin.upload();

        verify(core, times(2)).kopiereWettkampf();
        verify(kopie).getStringProperty(any(), any());
        verify(core, never()).getWettkampf();
    }
}
