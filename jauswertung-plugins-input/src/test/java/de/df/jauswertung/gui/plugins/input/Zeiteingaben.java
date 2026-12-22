package de.df.jauswertung.gui.plugins.input;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.core.zeiteingabe.Zeiteingabe;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.IPluginManager;

/**
 * Lets a mocked {@code SessionPlugin} hand out a real {@code Zeiteingabe} that sends its update events like the plugin
 * adapter: to the controller, with the requesting panel as source.
 */
final class Zeiteingaben {

    private Zeiteingaben() {
    }

    static void provide(SessionPlugin core, AWettkampf<?> wk, IPluginManager controller) {
        doAnswer(invocation -> {
            IFeature source = invocation.getArgument(0);
            return new Zeiteingabe(new WettkampfSession(wk, (_, _, _, _) -> {
            }), (reason, reasonBits, data, additionalInformation) -> controller.sendDataUpdateEvent(reason,
                    reasonBits, data, additionalInformation, source));
        }).when(core).createZeiteingabe(any());
    }
}
