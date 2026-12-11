package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelILS;

class ListOfMedalsPerDisciplinePrinterTest {

    private EinzelWettkampf wk;

    @BeforeEach
    void setUp() {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Altersklasse ak = new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
        ak.setEinzelwertung(true);
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, ak);

        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, ""));
    }

    @Test
    void ageGroupsWithoutMedalsAreNotPrinted() {
        assertTrue(ListOfMedalsPerDisciplinePrinter.medalTables(wk).isEmpty());
    }
}
