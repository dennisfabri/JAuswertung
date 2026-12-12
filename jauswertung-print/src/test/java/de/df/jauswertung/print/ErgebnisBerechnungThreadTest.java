package de.df.jauswertung.print;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.Zielrichterentscheid;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;

class ErgebnisBerechnungThreadTest {

    private final List<Boolean> berechnetAufEdt = new CopyOnWriteArrayList<>();

    private EinzelWettkampf wettkampf() {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen()) {
            @Override
            public LinkedList<Zielrichterentscheid<Teilnehmer>> getZielrichterentscheide() {
                berechnetAufEdt.add(SwingUtilities.isEventDispatchThread());
                return super.getZielrichterentscheide();
            }
        };
        Teilnehmer t = wk.createTeilnehmer("", "Name", "Vorname", 2000, false, "Gliederung", 0, "");
        t.setZeit(0, 6500);
        t.setZeit(1, 6500);
        wk.addSchwimmer(t);
        return wk;
    }

    @Test
    void endergebnisseWerdenNichtAufDemEdtBerechnet() {
        EinzelWettkampf wk = wettkampf();

        assertNotNull(PrintUtils.getFullPrintable(wk, wk.getRegelwerk().getAk(0), false, false, false, false, 0));

        assertFalse(berechnetAufEdt.isEmpty());
        assertFalse(berechnetAufEdt.contains(true), berechnetAufEdt.toString());
    }

    @Test
    void zwischenergebnisseWerdenNichtAufDemEdtBerechnet() {
        EinzelWettkampf wk = wettkampf();

        assertNotNull(PrintUtils.getIntermediatePrintable(wk, 1, wk.getRegelwerk().getAk(0), false, false, false, false, 0));

        assertFalse(berechnetAufEdt.isEmpty());
        assertFalse(berechnetAufEdt.contains(true), berechnetAufEdt.toString());
    }
}
