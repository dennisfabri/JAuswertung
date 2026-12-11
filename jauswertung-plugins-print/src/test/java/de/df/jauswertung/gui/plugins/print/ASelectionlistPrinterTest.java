package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.util.DataTableUtils.RegistrationDetails;

class ASelectionlistPrinterTest {

    private static final RegistrationDetails DETAILS = RegistrationDetails.SHORT_WITH_TEAMMEMBERS;

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void offersOneEntryPerPrintedColumn(boolean einzel) {
        assertEquals(RegistrationColumns.count(einzel, DETAILS), ASelectionlistPrinter.columnSelection(einzel).getTexts().length);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void deselectingReportedPointsRemovesOnlyThatColumn(boolean einzel) {
        List<String> titles = titlesWithout(einzel, "ReportedPoints");

        assertFalse(titles.contains(I18n.get("ReportedPoints")));
        assertTrue(titles.contains(I18n.get("ReportedRank")));
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void deselectingQualificationRemovesThatColumn(boolean einzel) {
        assertFalse(titlesWithout(einzel, "Qualification").contains(I18n.get("QualificationShort")));
    }

    private static List<String> titlesWithout(boolean einzel, String key) {
        return RegistrationColumns.titlesWithout(einzel, DETAILS, ASelectionlistPrinter.columnSelection(einzel), key);
    }
}
