package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;

class JSelectionDialogTest {

    private static final int MALE = 1;

    @Test
    void ageGroupWithFewerDisciplinesDoesNotLowerTheDisciplineOfTheFollowingOnes() {
        EinzelWettkampf wk = competition(false, 1, 2);
        Teilnehmer t = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 1, "");
        t.setZeit(0, 6000);
        wk.addSchwimmer(t);

        assertFalse(JSelectionDialog.completeness(wk, 1)[MALE][1]);
    }

    @Test
    void lastDisciplineIsCheckedForAgeGroupsWithFewerDisciplines() {
        EinzelWettkampf wk = competition(false, 1, 2);
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, ""));

        assertFalse(JSelectionDialog.completeness(wk, 1)[MALE][0]);
    }

    @Test
    void missingZusatzwertungIsIncomplete() {
        EinzelWettkampf wk = competition(true, 1);
        Teilnehmer t = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, "");
        t.setZeit(0, 6000);
        wk.addSchwimmer(t);

        assertFalse(JSelectionDialog.completeness(wk, ASchwimmer.DISCIPLINE_NUMBER_ZW)[MALE][0]);
    }

    @Test
    void enteredZusatzwertungIsComplete() {
        EinzelWettkampf wk = competition(true, 1);
        Teilnehmer t = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, "");
        t.setHLWPunkte(0, 200);
        wk.addSchwimmer(t);

        assertTrue(JSelectionDialog.completeness(wk, ASchwimmer.DISCIPLINE_NUMBER_ZW)[MALE][0]);
    }

    private static EinzelWettkampf competition(boolean zusatzwertung, int... disciplineCounts) {
        Regelwerk regelwerk = new Regelwerk(disciplineCounts.length, true, "");
        for (int x = 0; x < disciplineCounts.length; x++) {
            Disziplin[] disziplinen = new Disziplin[disciplineCounts[x]];
            for (int y = 0; y < disziplinen.length; y++) {
                disziplinen[y] = new Disziplin("D" + y, 1, 50, 1);
            }
            regelwerk.setAk(x, new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, zusatzwertung));
        }
        return new EinzelWettkampf(regelwerk, new Strafen());
    }
}
