package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.awt.print.Printable;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.laufliste.OWSelection;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.EditMode;
import de.df.jauswertung.gui.util.OWUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.api.PrintableCreator;

class APrinterRundenTest {

    private static final class Rundendrucker extends APrinter<String> {

        final List<String> erzeugt = new CopyOnWriteArrayList<>();

        Rundendrucker(CorePlugin core) {
            super(mock(IPluginManager.class), core, "Rundenjob");
        }

        @Override
        protected String captureSelection() {
            return "Notizen";
        }

        @Override
        protected void requestSelection(Ausgabe ausgabe, Consumer<String> weiter) {
            requestSelectionJeRunde(ausgabe, weiter, (auswahl, runden) -> auswahl + " " + runden.length);
        }

        @Override
        protected Printable create(String selection) {
            erzeugt.add(selection);
            return mock(Printable.class);
        }

        @Override
        public JPanel getPanel() {
            return null;
        }

        @Override
        public String getName() {
            return "Runden";
        }

        @Override
        public <T extends ASchwimmer> void dataUpdated(UpdateEvent due, AWettkampf<T> wk, AWettkampf<T> filteredwk) {
        }
    }

    private final AWettkampf<?> wettkampf = mock(AWettkampf.class);
    private final CorePlugin core = mock(CorePlugin.class);

    APrinterRundenTest() {
        doReturn(wettkampf).when(core).getWettkampf();
    }

    @Test
    void imLaufbasiertenWettkampfKommenDieGewaehltenRundenZurAuswahl() throws Exception {
        when(wettkampf.isHeatBased()).thenReturn(true);
        Rundendrucker drucker = new Rundendrucker(core);
        ArgumentCaptor<PrintableCreator> creator = ArgumentCaptor.forClass(PrintableCreator.class);

        aufDemEdt(() -> {
            try (MockedStatic<OWUtils> ow = rundenwahl(new OWSelection[] { mock(OWSelection.class), mock(OWSelection.class) });
                    MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                drucker.preview();
                executor.verify(() -> PrintExecutor.preview(any(), creator.capture(), eq("Rundenjob"), any(), anyList()));
            }
        });
        creator.getValue().create();

        assertEquals(List.of("Notizen 2"), drucker.erzeugt);
    }

    @Test
    void abgebrocheneRundenwahlGibtNichtsAus() throws Exception {
        when(wettkampf.isHeatBased()).thenReturn(true);
        Rundendrucker drucker = new Rundendrucker(core);

        aufDemEdt(() -> {
            try (MockedStatic<OWUtils> ow = rundenwahl(null);
                    MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                drucker.print();
                executor.verifyNoInteractions();
            }
        });
    }

    @Test
    void ohneLaeufeWirdNichtNachRundenGefragt() throws Exception {
        Rundendrucker drucker = new Rundendrucker(core);
        ArgumentCaptor<PrintableCreator> creator = ArgumentCaptor.forClass(PrintableCreator.class);

        aufDemEdt(() -> {
            try (MockedStatic<OWUtils> ow = mockStatic(OWUtils.class);
                    MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                drucker.print();
                ow.verifyNoInteractions();
                executor.verify(() -> PrintExecutor.print(creator.capture(), eq("Rundenjob"), eq(true), any()));
            }
        });
        creator.getValue().create();

        assertEquals(List.of("Notizen"), drucker.erzeugt);
    }

    @Test
    void rundenfolgeRichtetSichNachDemRegelwerk() {
        OWSelection vorlauf = mock(OWSelection.class);
        OWSelection finale = mock(OWSelection.class);
        Regelwerk regelwerk = mock(Regelwerk.class);
        when(regelwerk.getRundenId(vorlauf)).thenReturn(3);
        when(regelwerk.getRundenId(finale)).thenReturn(7);
        doReturn(regelwerk).when(wettkampf).getRegelwerk();
        OWSelection[] gewaehlt = { finale, vorlauf };

        OWSelection[] sortiert = new Rundendrucker(core).inRundenfolge(gewaehlt);

        assertArrayEquals(new OWSelection[] { vorlauf, finale }, sortiert);
        assertArrayEquals(new OWSelection[] { finale, vorlauf }, gewaehlt);
    }

    @SuppressWarnings("unchecked")
    private static MockedStatic<OWUtils> rundenwahl(OWSelection[] runden) {
        MockedStatic<OWUtils> ow = mockStatic(OWUtils.class);
        ow.when(() -> OWUtils.showRoundMultiSelector(any(), any(), eq("Laufliste auswählen"),
                eq("Laufliste zum Drucken auswählen"), eq(EditMode.READ), any())).thenAnswer(aufruf -> {
                    ((Consumer<OWSelection[]>) aufruf.getArgument(5)).accept(runden);
                    return null;
                });
        return ow;
    }

    private static void aufDemEdt(Runnable r) throws Exception {
        try {
            SwingUtilities.invokeAndWait(r);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Error error) {
                throw error;
            }
            throw e;
        }
    }
}
