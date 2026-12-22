package de.df.jauswertung.gui.plugins.importexport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;

import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import org.apache.poi.hssf.OldExcelFormatException;
import org.apache.poi.hssf.record.RecordInputStream.LeftoverDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import de.df.jauswertung.io.TableEntryException;
import de.df.jauswertung.io.TableException;
import de.df.jauswertung.io.TableFormatException;
import de.df.jauswertung.io.exception.NotEnabledException;
import de.df.jauswertung.io.exception.NotSupportedException;
import de.df.jutils.gui.util.DialogUtils;

class JImportWizardTest {

    @Test
    void entryErrorTitleNamesCellAndFile() {
        TableEntryException tee = new TableEntryException("x", "/tmp/meldungen/verein-a.xlsx", "Tabelle1", 6, 2);

        assertEquals("Fehler in \"Tabelle1 C7\" der Datei \"verein-a.xlsx\"", JImportWizard.getEntryErrorTitle(tee));
    }

    @Test
    void entryErrorTitleWithoutFileNamesOnlyTheCell() {
        TableEntryException tee = new TableEntryException("x", null, "Tabelle1", 6, 2);

        assertEquals("Fehler in \"Tabelle1 C7\"", JImportWizard.getEntryErrorTitle(tee));
    }

    static Stream<Exception> fehler() {
        return Stream.of(new TableEntryException("x", "a.xlsx", "Tabelle1", 6, 2),
                         new TableFormatException(new int[]{0}, "a.xlsx", "Tabelle1"),
                         new TableException("x", "a.xlsx", "Tabelle1"),
                         new NotSupportedException(),
                         new NotEnabledException(),
                         new IOException("x"),
                         new OldExcelFormatException("x"),
                         new LeftoverDataException(1, 2));
    }

    @SuppressWarnings("unchecked")
    private static Callable<Object> scheitertMit(Exception fehler) throws Exception {
        Callable<Object> importCall = Mockito.mock(Callable.class);
        Mockito.when(importCall.call()).thenThrow(fehler);
        return importCall;
    }

    @Test
    void erfolgreicherImportLiefertDasErgebnis() throws Exception {
        Object ergebnis = new Object();

        assertEquals(ergebnis, JImportWizard.importiere(null, () -> ergebnis, () -> true));
    }

    @ParameterizedTest
    @MethodSource("fehler")
    void fehlgeschlagenerImportLiefertKeinErgebnisUndZeigtDenFehler(Exception fehler) throws Exception {
        try (MockedStatic<DialogUtils> dialoge = Mockito.mockStatic(DialogUtils.class)) {
            assertNull(JImportWizard.importiere(null, scheitertMit(fehler), () -> true));

            dialoge.verify(() -> DialogUtils.warn(any(), any(), any(), any()));
        }
    }

    @ParameterizedTest
    @MethodSource("fehler")
    void fehlgeschlagenerImportOhneAnzeigeZeigtKeinenDialog(Exception fehler) throws Exception {
        try (MockedStatic<DialogUtils> dialoge = Mockito.mockStatic(DialogUtils.class)) {
            assertNull(JImportWizard.importiere(null, scheitertMit(fehler), () -> false));

            dialoge.verifyNoInteractions();
        }
    }
}
