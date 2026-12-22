package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.gui.util.DataTableUtils;
import de.df.jauswertung.gui.util.SelectionConstructor;


class RegistrationPrinterTest {

    @Test
    void preselectsIndividualColumns() {
        assertEquals(RegistrationColumns.texts("Startnumber", "FamilyName", "FirstName", "YearOfBirth", "Organisation", "AgeGroup", "Sex", "ReportedPoints"),
                RegistrationColumns.preselected(auswahl(true)));
    }

    @Test
    void preselectsTeamColumns() {
        assertEquals(RegistrationColumns.texts("Startnumber", "Name", "Organisation", "AgeGroup", "Sex", "ReportedPoints"),
                RegistrationColumns.preselected(auswahl(false)));
    }

    private static SelectionConstructor auswahl(boolean einzel) {
        return DataTableUtils.registrationColumnSelection(RegistrationPrinter.DETAILS, einzel, RegistrationPrinter.VORAUSWAHL);
    }
}
