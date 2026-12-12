package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;

class ImportUtilsDisziplinTest {

    private static final Altersklasse AK = altersklasse();

    @ParameterizedTest
    @ValueSource(strings = { "50m Rückenlage ohne Armtätigkeit", "50m RoA", "50m Rückenlage ohne Arme",
            "50m Rückenschwimmen" })
    void erkenntRueckenlageOhneArmtaetigkeit(String titel) {
        assertEquals(1, ImportUtils.getDisciplineIndex(AK, titel));
    }

    private static Altersklasse altersklasse() {
        Disziplin[] disziplinen = { new Disziplin("50m Hindernisschwimmen", 1, 50, 1),
                new Disziplin("50m Rückenlage ohne Armtätigkeit", 1, 50, 1) };
        return new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
    }
}
