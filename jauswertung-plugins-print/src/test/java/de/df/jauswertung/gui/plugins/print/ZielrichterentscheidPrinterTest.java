package de.df.jauswertung.gui.plugins.print;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.InvocationTargetException;
import java.util.LinkedList;
import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Zielrichterentscheid;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.util.ZielrichterentscheidUtils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.api.PrintableCreator;

class ZielrichterentscheidPrinterTest {

    @Test
    void abgelehnteWarnungGibtNichtsAus() throws Exception {
        mitFehlerhaftenEntscheiden(false, (drucker, executor) -> {
            drucker.print();
            drucker.preview();
            executor.verifyNoInteractions();
        });
    }

    @Test
    void bestaetigteWarnungDruckt() throws Exception {
        mitFehlerhaftenEntscheiden(true, (drucker, executor) -> {
            drucker.print();
            executor.verify(() -> PrintExecutor.print(any(PrintableCreator.class), eq(I18n.get("Zielrichterentscheide")), eq(true), any()));
        });
    }

    @Test
    void bestaetigteWarnungZeigtVorschau() throws Exception {
        mitFehlerhaftenEntscheiden(true, (drucker, executor) -> {
            drucker.preview();
            executor.verify(
                    () -> PrintExecutor.preview(any(), any(PrintableCreator.class), eq(I18n.get("Zielrichterentscheide")), any(), anyList()));
        });
    }

    private interface Pruefung {
        void mit(ZielrichterentscheidPrinter drucker, MockedStatic<PrintExecutor> executor);
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void mitFehlerhaftenEntscheiden(boolean trotzdemAusgeben, Pruefung pruefung) throws Exception {
        SessionPlugin core = mock(SessionPlugin.class);
        doReturn(mock(AWettkampf.class)).when(core).getFilteredWettkampf();
        LinkedList[] entscheide = { new LinkedList<>(), new LinkedList<>(List.of(mock(Zielrichterentscheid.class))) };
        aufDemEdt(() -> {
            try (MockedStatic<ZielrichterentscheidUtils> utils = mockStatic(ZielrichterentscheidUtils.class);
                    MockedStatic<DialogUtils> dialoge = mockStatic(DialogUtils.class);
                    MockedStatic<PrintExecutor> executor = mockStatic(PrintExecutor.class)) {
                utils.when(() -> ZielrichterentscheidUtils.checkZielrichterentscheide(any())).thenReturn(entscheide);
                dialoge.when(() -> DialogUtils.askAndWarn(any(), anyString(), anyString(), anyString()))
                        .thenReturn(trotzdemAusgeben);
                pruefung.mit(new ZielrichterentscheidPrinter(mock(IPluginManager.class), core), executor);
            }
        });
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
