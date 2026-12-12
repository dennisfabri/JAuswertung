package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.awt.print.Printable;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.api.PrintableCreator;

class APrinterTest {

    private static final class Testdrucker extends APrinter<Integer> {

        final JComboBox<String> auswahl = new JComboBox<>(new String[] { "a", "b", "c" });
        final List<String> ablauf = new CopyOnWriteArrayList<>();
        boolean abbrechen;

        Testdrucker() {
            super(mock(IPluginManager.class), "Testjob");
        }

        @Override
        protected Integer captureSelection() {
            ablauf.add("captureSelection " + SwingUtilities.isEventDispatchThread());
            return auswahl.getSelectedIndex();
        }

        @Override
        protected Printable create(Integer selection) {
            ablauf.add("create " + selection + " " + SwingUtilities.isEventDispatchThread());
            return mock(Printable.class);
        }

        @Override
        protected void requestSelection(Ausgabe ausgabe, Consumer<Integer> weiter) {
            ablauf.add("requestSelection " + ausgabe);
            if (!abbrechen) {
                super.requestSelection(ausgabe, weiter);
            }
        }

        @Override
        protected List<JComponent> getBedienelemente() {
            return List.of(auswahl);
        }

        @Override
        public String getName() {
            return "Test";
        }

        @Override
        public <T extends ASchwimmer> void dataUpdated(UpdateEvent due, AWettkampf<T> wk, AWettkampf<T> filteredwk) {
        }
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

    @Test
    void vorschauBautAusDerAufDemEdtGelesenenAuswahl() throws Exception {
        Testdrucker drucker = new Testdrucker();
        drucker.auswahl.setSelectedIndex(1);
        ArgumentCaptor<PrintableCreator> creator = ArgumentCaptor.forClass(PrintableCreator.class);

        aufDemEdt(() -> {
            try (MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                drucker.preview();
                executor.verify(() -> PrintExecutor.preview(any(), creator.capture(), eq("Testjob"), any(), anyList()));
            }
            drucker.auswahl.setSelectedIndex(2);
        });
        creator.getValue().create();

        assertEquals(List.of("requestSelection VORSCHAU", "captureSelection true", "create 1 false"), drucker.ablauf);
    }

    @Test
    void druckBautAusDerAufDemEdtGelesenenAuswahl() throws Exception {
        Testdrucker drucker = new Testdrucker();
        drucker.auswahl.setSelectedIndex(1);
        ArgumentCaptor<PrintableCreator> creator = ArgumentCaptor.forClass(PrintableCreator.class);

        aufDemEdt(() -> {
            try (MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                drucker.print();
                executor.verify(() -> PrintExecutor.print(creator.capture(), eq("Testjob"), eq(true), any()));
            }
            drucker.auswahl.setSelectedIndex(2);
        });
        creator.getValue().create();

        assertEquals(List.of("requestSelection DRUCK", "captureSelection true", "create 1 false"), drucker.ablauf);
    }

    @Test
    void knoepfeLoesenDruckUndVorschauAusUndWerdenGemeinsamGesperrt() throws Exception {
        Testdrucker drucker = new Testdrucker();
        drucker.abbrechen = true;

        aufDemEdt(() -> {
            drucker.getPrintButton().doClick();
            drucker.getPreviewButton().doClick();
            drucker.setAusgabeMoeglich(false);
        });

        assertEquals(List.of("requestSelection DRUCK", "requestSelection VORSCHAU"), drucker.ablauf);
        assertFalse(drucker.getPrintButton().isEnabled());
        assertFalse(drucker.getPreviewButton().isEnabled());
    }

    @Test
    void panelZeigtBedienelementeVorVorschauUndDruck() throws Exception {
        Testdrucker drucker = new Testdrucker();
        JPanel[] panels = new JPanel[2];

        aufDemEdt(() -> {
            panels[0] = drucker.getPanel();
            panels[1] = drucker.getPanel();
        });

        assertSame(panels[0], panels[1]);
        assertEquals(List.of(drucker.auswahl, drucker.getPreviewButton(), drucker.getPrintButton()),
                List.of(panels[0].getComponents()));
    }

    @Test
    void ohneAuswahlWirdNichtsAusgegeben() throws Exception {
        Testdrucker drucker = new Testdrucker();
        drucker.abbrechen = true;

        aufDemEdt(() -> {
            try (MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                drucker.print();
                drucker.preview();
                executor.verifyNoInteractions();
            }
        });

        assertEquals(List.of("requestSelection DRUCK", "requestSelection VORSCHAU"), drucker.ablauf);
    }
}
