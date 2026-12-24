package de.df.jauswertung.gui.plugins.elektronischezeit;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.plugin.IPlugin;
import de.df.jutils.plugin.IPluginManager;

/**
 * Electronic timing stores a time typed for a lane through the service {@code core.zeiteingabe.ZeiteingabeService}.
 */
class ETDLRGStrategyTest {

    @Test
    void eineEingegebeneZeitWirdInDerDisziplinDerBahnGespeichertUndGemeldet() {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, 4);
        Teilnehmer schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        wk.getLaufliste().add(Integer.MAX_VALUE).setSchwimmer(schwimmer, 1, 2);
        IPluginManager controller = mock(IPluginManager.class);
        IPlugin plugin = mock(IPlugin.class);
        ZeiteingabeService zeiteingabe = new ZeiteingabeService(new WettkampfSession(wk, (_, _, _, _) -> {
        }), (reason, reasonBits, data, additionalInformation) -> controller.sendDataUpdateEvent(reason, reasonBits,
                data, additionalInformation, plugin));
        ETDLRGStrategy<Teilnehmer> strategy = new ETDLRGStrategy<>(controller, plugin, null, wk, zeiteingabe);

        strategy.setTime(0, 2, 6000);

        assertEquals(6000, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, plugin);
    }
}
