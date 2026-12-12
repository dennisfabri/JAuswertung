package de.df.jauswertung.misc.recupdater;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.df.jutils.util.Feedback;
import de.df.jutils.util.NullFeedback;

class RecordsUpdaterTest {

    @ParameterizedTest
    @CsvSource({ "'1:05,23', 6523", "ja, 0", "yes, 0", "x, 0" })
    void readsTimeCell(String cell, int expected) throws Exception {
        Object[][] sheet = {
                { "Wettkampf", "Altersklasse", "m/w", "Disziplin", "Zeit", "Name" },
                { "", "", "", "", "", "" },
                { "DEM2025", "AK Offen", "m", "100m Lifesaver", cell, "Max Muster" }
        };

        List<Record> records = tablesToRecords(new String[] { "Einzel" }, new Object[][][] { sheet });

        assertEquals(expected, records.getFirst().getTime());
    }

    @SuppressWarnings("unchecked")
    private static List<Record> tablesToRecords(String[] titles, Object[][][] tables) throws Exception {
        Method m = RecordsUpdater.class.getDeclaredMethod("tablesToRecords", Feedback.class, String[].class,
                Object[][][].class);
        m.setAccessible(true);
        return (List<Record>) m.invoke(null, new NullFeedback(), titles, tables);
    }
}
