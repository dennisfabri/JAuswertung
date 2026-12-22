package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.gui.util.DataTableUtils;
import de.df.jauswertung.gui.util.SelectionConstructor;


class RegisteredTimesPrinterTest {

    @Test
    void preselectsIndividualColumns() {
        assertEquals(RegistrationColumns.texts("FamilyName", "FirstName", "YearOfBirth", "Organisation", "Qualifikationsebene", "Qualification"),
                RegistrationColumns.preselected(auswahl(true)));
    }

    @Test
    void preselectsTeamColumns() {
        assertEquals(RegistrationColumns.texts("Name", "Organisation", "Qualifikationsebene", "Qualification"),
                RegistrationColumns.preselected(auswahl(false)));
    }

    private static SelectionConstructor auswahl(boolean einzel) {
        return DataTableUtils.registrationColumnSelection(RegisteredTimesPrinter.DETAILS, einzel, WeitermeldungPrinter.VORAUSWAHL);
    }
}
