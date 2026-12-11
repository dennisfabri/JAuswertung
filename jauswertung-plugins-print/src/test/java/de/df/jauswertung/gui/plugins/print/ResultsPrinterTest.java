package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;

class ResultsPrinterTest {

    private static final int FEMALE = 0;
    private static final int MALE = 1;

    private EinzelWettkampf wk;

    @BeforeEach
    void setUp() {
        Regelwerk regelwerk = new Regelwerk(3, true, "");
        for (int x = 0; x < 3; x++) {
            Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
            regelwerk.setAk(x, new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, false));
        }
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 2, ""));
    }

    @Test
    void ageGroupWithoutTimesIsIncomplete() {
        assertFalse(ResultsPrinter.isSelectionComplete(wk, selection(MALE, 2)));
    }

    @Test
    void ageGroupWithoutSwimmersIsComplete() {
        assertTrue(ResultsPrinter.isSelectionComplete(wk, selection(FEMALE, 2)));
    }

    private static boolean[][] selection(int sex, int ageGroup) {
        boolean[][] selected = new boolean[2][3];
        selected[sex][ageGroup] = true;
        return selected;
    }
}
