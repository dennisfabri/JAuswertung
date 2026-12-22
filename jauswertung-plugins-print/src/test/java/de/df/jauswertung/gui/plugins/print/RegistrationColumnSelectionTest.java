package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.df.jauswertung.gui.util.DataTableUtils;
import de.df.jauswertung.gui.util.DataTableUtils.Meldespalte;
import de.df.jauswertung.gui.util.DataTableUtils.RegistrationDetails;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.SelectionConstructor;

class RegistrationColumnSelectionTest {

    static Stream<Arguments> varianten() {
        List<Arguments> result = new ArrayList<>();
        for (RegistrationDetails details : List.of(RegistrationDetails.SHORT, RegistrationDetails.SHORT_WITH_TEAMMEMBERS,
                RegistrationDetails.WITHOUT_IMPORT_ID)) {
            result.add(Arguments.of(details, true));
            result.add(Arguments.of(details, false));
        }
        return result.stream();
    }

    @ParameterizedTest
    @MethodSource("varianten")
    void offersOneEntryPerSelectableColumn(RegistrationDetails details, boolean einzel) {
        assertEquals(RegistrationColumns.selectableCount(einzel, details), auswahl(details, einzel).getTexts().length);
    }

    @ParameterizedTest
    @MethodSource("varianten")
    void offersEntriesInColumnOrder(RegistrationDetails details, boolean einzel) {
        List<String> expected = new ArrayList<>(RegistrationColumns.texts("Startnumber"));
        expected.addAll(einzel ? RegistrationColumns.texts("FamilyName", "FirstName", "YearOfBirth")
                : RegistrationColumns.texts("Name"));
        expected.addAll(RegistrationColumns.texts("Organisation", "Qualifikationsebene", "AgeGroup", "Sex", "ReportedRank",
                "ReportedPoints", "Protocol", "AusserKonkurrenz", "Comment", "Startunterlagenkontrolle", "Qualification"));
        if (!einzel && details == RegistrationDetails.SHORT_WITH_TEAMMEMBERS) {
            expected.addAll(RegistrationColumns.texts("Teammembers"));
        }

        assertEquals(expected, List.of(auswahl(details, einzel).getTexts()));
    }

    @ParameterizedTest
    @MethodSource("varianten")
    void preselectsOnlyGivenColumns(RegistrationDetails details, boolean einzel) {
        SelectionConstructor sc = DataTableUtils.registrationColumnSelection(details, einzel,
                EnumSet.of(Meldespalte.STARTNUMMER, Meldespalte.MELDEPUNKTE));

        assertEquals(RegistrationColumns.texts("Startnumber", "ReportedPoints"), RegistrationColumns.preselected(sc));
    }

    @ParameterizedTest
    @MethodSource("varianten")
    void deselectingReportedPointsRemovesOnlyThatColumn(RegistrationDetails details, boolean einzel) {
        List<String> titles = RegistrationColumns.titlesWithout(einzel, details, auswahl(details, einzel), "ReportedPoints");

        assertFalse(titles.contains(I18n.get("ReportedPoints")));
        assertTrue(titles.contains(I18n.get("ReportedRank")));
    }

    @ParameterizedTest
    @MethodSource("varianten")
    void deselectingQualificationRemovesThatColumn(RegistrationDetails details, boolean einzel) {
        assertFalse(RegistrationColumns.titlesWithout(einzel, details, auswahl(details, einzel), "Qualification")
                .contains(I18n.get("QualificationShort")));
    }

    @ParameterizedTest
    @MethodSource("varianten")
    void labelsReportedRankAsMeldeplatz(RegistrationDetails details, boolean einzel) {
        assertTrue(List.of(auswahl(details, einzel).getTexts()).contains("Meldeplatz"));
    }

    private static SelectionConstructor auswahl(RegistrationDetails details, boolean einzel) {
        return DataTableUtils.registrationColumnSelection(details, einzel, EnumSet.noneOf(Meldespalte.class));
    }
}
