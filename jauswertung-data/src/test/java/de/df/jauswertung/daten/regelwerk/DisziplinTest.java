package de.df.jauswertung.daten.regelwerk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DisziplinTest {

    @Test
    void eineNeueDisziplinHatKeinenRecWert() {
        assertEquals(0, new Disziplin().getRec());
    }
}
