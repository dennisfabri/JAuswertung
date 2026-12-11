package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.util.DataTableUtils;
import de.df.jauswertung.util.DataTableUtils.RegistrationDetails;
import de.df.jauswertung.util.SelectionConstructor;
import de.df.jutils.gui.jtable.ExtendedTableModel;

class ASelectionlistPrinterTest {

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void offersOneEntryPerPrintedColumn(boolean einzel) {
        SelectionConstructor sc = ASelectionlistPrinter.columnSelection(einzel);

        assertEquals(table(einzel, null).getColumnCount(), sc.getTexts().length);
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
        List<String> titles = titlesWithout(einzel, "Qualification");

        assertFalse(titles.contains(I18n.get("QualificationShort")));
    }

    private static List<String> titlesWithout(boolean einzel, String key) {
        SelectionConstructor sc = ASelectionlistPrinter.columnSelection(einzel);
        boolean[] selected = new boolean[sc.getTexts().length];
        Arrays.fill(selected, true);
        selected[Arrays.asList(sc.getTexts()).indexOf(I18n.get(key))] = false;

        ExtendedTableModel tm = table(einzel, selected);
        List<String> titles = new ArrayList<>();
        for (int x = 0; x < tm.getColumnCount(); x++) {
            titles.add(tm.getColumnName(x));
        }
        return titles;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static ExtendedTableModel table(boolean einzel, boolean[] selected) {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Altersklasse ak = new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
        Regelwerk regelwerk = new Regelwerk(1, einzel, "");
        regelwerk.setAk(0, ak);
        AWettkampf wk = einzel ? new EinzelWettkampf(regelwerk, new Strafen())
                : new MannschaftWettkampf(regelwerk, new Strafen());
        return DataTableUtils.registration(wk, null, RegistrationDetails.SHORT_WITH_TEAMMEMBERS, selected, false,
                null);
    }
}
