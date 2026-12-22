package de.df.jauswertung.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILS;

class SchwimmerUtilsCheckTimeTest {

    private static final int REKORD = 6000;

    private static Teilnehmer schwimmer(String formel) {
        Disziplin[] disziplinen = { new Disziplin("A", REKORD, 50, 1), new Disziplin("B", REKORD, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, formel);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        Teilnehmer schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        return schwimmer;
    }

    @Test
    void eineZeitSchnellerAlsDerRekordIstUnplausibel() {
        Teilnehmer s = schwimmer(FormelDLRG2007.ID);

        assertFalse(SchwimmerUtils.checkTime(s, 1, REKORD - 1));
    }

    @Test
    void derRekordSelbstUndLangsamereZeitenSindPlausibel() {
        Teilnehmer s = schwimmer(FormelDLRG2007.ID);

        assertTrue(SchwimmerUtils.checkTime(s, 1, REKORD));
        assertTrue(SchwimmerUtils.checkTime(s, 1, REKORD + 1));
    }

    @Test
    void keineZeitIstPlausibel() {
        Teilnehmer s = schwimmer(FormelDLRG2007.ID);

        assertTrue(SchwimmerUtils.checkTime(s, 1, 0));
    }

    @Test
    void ohneDlrgWertungWirdNichtGeprueft() {
        Teilnehmer s = schwimmer(FormelILS.ID);

        assertTrue(SchwimmerUtils.checkTime(s, 1, 1));
    }

    @Test
    void dieZeitWirdNichtGespeichert() {
        Teilnehmer s = schwimmer(FormelDLRG2007.ID);

        SchwimmerUtils.checkTime(s, 1, REKORD - 1);

        assertEquals(0, s.getZeit(1));
    }

    @Test
    void ohneZeitangabePrueftSieDieGespeicherteZeit() {
        Teilnehmer s = schwimmer(FormelDLRG2007.ID);
        s.setZeit(1, REKORD - 1);

        assertFalse(SchwimmerUtils.checkTime(s, 1));
        assertTrue(SchwimmerUtils.checkTime(s, 0));
    }
}
