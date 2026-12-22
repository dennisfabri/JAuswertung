package de.df.jauswertung.gui.plugins.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;

import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Filter;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.UpdateEventConstants;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

class FilterPluginTest {

    @Test
    void dasZuruecksetzenDesFiltersIstAlsAenderungMarkiertUndWirdDanachGemeldet() throws Exception {
        EinzelWettkampf wk = new EinzelWettkampf(new Regelwerk(1, true, FormelILSFinals.ID), new Strafen());
        wk.setFilter(new Filter[] { new Filter("Alle", null), new Filter("A", new String[] { "A" }) });
        wk.setCurrentFilterIndex(1);
        AtomicInteger beimBeginn = new AtomicInteger(-1);
        AtomicInteger beimEnde = new AtomicInteger(-1);
        Modellaenderung aenderung = mock(Modellaenderung.class);
        doAnswer(_ -> {
            beimEnde.set(wk.getCurrentFilterIndex());
            return null;
        }).when(aenderung).close();
        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doAnswer(_ -> {
            beimBeginn.set(wk.getCurrentFilterIndex());
            return aenderung;
        }).when(core).beginneModellaenderung();
        IPluginManager controller = mock(IPluginManager.class);
        doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), any());

        SwingUtilities.invokeAndWait(() -> {
            FilterPlugin plugin = new FilterPlugin();
            plugin.setController(controller, "uid");
            plugin.getMenues();
            plugin.getQuickButtons();
            plugin.dataUpdated(new UpdateEvent("Test", UpdateEventConstants.REASON_FILTERS_CHANGED, null, null, null));
        });

        InOrder reihenfolge = inOrder(aenderung, controller);
        reihenfolge.verify(aenderung, timeout(5000)).close();
        reihenfolge.verify(controller, timeout(5000)).sendDataUpdateEvent(any(), anyLong(), any());
        assertEquals(1, beimBeginn.get());
        assertEquals(0, beimEnde.get());
    }
}
