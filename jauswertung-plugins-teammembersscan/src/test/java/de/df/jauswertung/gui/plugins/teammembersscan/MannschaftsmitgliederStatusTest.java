package de.df.jauswertung.gui.plugins.teammembersscan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.Geschlecht;
import de.df.jauswertung.daten.Mannschaft;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitglied;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.valueobjects.Team;

class MannschaftsmitgliederStatusTest {

    private static final int AK_MAX_5 = 0;
    private static final int AK_MAX_6 = 1;

    private MannschaftWettkampf wk;

    @BeforeEach
    void setUp() {
        Regelwerk regelwerk = new Regelwerk(2, false, FormelDLRG2007.ID);
        Disziplin[] disziplinen = { new Disziplin("4x50m", 6000, 50, 4) };
        for (int x = 0; x < regelwerk.size(); x++) {
            regelwerk.setAk(x, new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, false));
        }
        regelwerk.getAk(AK_MAX_5).setMemberCounts(4, 5);
        regelwerk.getAk(AK_MAX_6).setMemberCounts(4, 6);
        wk = new MannschaftWettkampf(regelwerk, new Strafen());
    }

    @Test
    void wenigerNamenAlsMinimumIstUnvollstaendig() {
        Mannschaft m = mannschaft(AK_MAX_5, 3);

        assertEquals(MannschaftsmitgliederStatus.Unvollstaendig, MannschaftsmitgliederStatus.von(m, code(m), false));
        assertEquals(MannschaftsmitgliederStatus.Unvollstaendig, MannschaftsmitgliederStatus.von(m, code(m), true));
    }

    @Test
    void mehrNamenImCodeAlsMaximumIstUnvollstaendig() {
        Team code = code(mannschaft(AK_MAX_6, 6));
        Mannschaft m = mannschaft(AK_MAX_5, 5);

        assertEquals(MannschaftsmitgliederStatus.Unvollstaendig, MannschaftsmitgliederStatus.von(m, code, false));
        assertEquals(MannschaftsmitgliederStatus.Unvollstaendig, MannschaftsmitgliederStatus.von(m, code, true));
    }

    @Test
    void vollstaendigeMitgliederSindVollstaendig() {
        Mannschaft m = mannschaft(AK_MAX_5, 4);

        assertEquals(MannschaftsmitgliederStatus.Vollstaendig, MannschaftsmitgliederStatus.von(m, code(m), true));
    }

    @Test
    void fehlenderJahrgangMitStrikterMeldungIstNamen() {
        Mannschaft m = mannschaft(AK_MAX_5, 4);
        m.getMannschaftsmitglied(2).setJahrgang(0);

        assertEquals(MannschaftsmitgliederStatus.Namen, MannschaftsmitgliederStatus.von(m, code(m), true));
    }

    @Test
    void fehlendesGeschlechtMitStrikterMeldungIstNamen() {
        Mannschaft m = mannschaft(AK_MAX_5, 5);
        m.getMannschaftsmitglied(4).setGeschlecht(Geschlecht.unbekannt);

        assertEquals(MannschaftsmitgliederStatus.Namen, MannschaftsmitgliederStatus.von(m, code(m), true));
    }

    @Test
    void fehlendeAngabenOhneStrikteMeldungSindVollstaendig() {
        Mannschaft m = mannschaft(AK_MAX_5, 4);
        m.getMannschaftsmitglied(2).setJahrgang(0);
        m.getMannschaftsmitglied(3).setGeschlecht(Geschlecht.unbekannt);

        assertEquals(MannschaftsmitgliederStatus.Vollstaendig, MannschaftsmitgliederStatus.von(m, code(m), false));
    }

    private Mannschaft mannschaft(int ak, int mitglieder) {
        Mannschaft m = wk.createMannschaft("Team", true, "Gliederung", ak, "");
        wk.addSchwimmer(m);
        for (int x = 0; x < mitglieder; x++) {
            Mannschaftsmitglied mm = m.getMannschaftsmitglied(x);
            mm.setVorname("Vorname " + x);
            mm.setNachname("Nachname " + x);
            mm.setGeschlecht(Geschlecht.maennlich);
            mm.setJahrgang(2000 + x);
        }
        return m;
    }

    private static Team code(Mannschaft m) {
        return new Team(m, null);
    }
}
