package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ImportUtilsGeschlechtTest {

    @ParameterizedTest
    @ValueSource(strings = { "m", "männlich", "Männlich", "männl.", "male" })
    void erkenntMaennlich(String zelle) throws Exception {
        assertTrue(ImportUtils.getMaennlich(null, zelle, 0, 1, "Tabelle", "datei.xlsx"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "w", "weiblich", "weibl.", "female" })
    void erkenntWeiblich(String zelle) throws Exception {
        assertFalse(ImportUtils.getMaennlich(null, zelle, 0, 1, "Tabelle", "datei.xlsx"));
    }
}
