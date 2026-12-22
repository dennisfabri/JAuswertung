package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.laufliste.OWLaufliste;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jutils.plugin.IPluginManager;

class ResultsPerDisciplinePrinterTest {

    private final ResultsPerDisciplinePrinter printer = new ResultsPerDisciplinePrinter(mock(IPluginManager.class),
            mock(SessionPlugin.class));

    @Test
    void exportIstImLaufbasiertenWettkampfMitLaeufenMoeglich() {
        AWettkampf<?> wk = mock(AWettkampf.class);
        OWLaufliste<?> laufliste = mock(OWLaufliste.class);
        when(wk.isHeatBased()).thenReturn(true);
        doReturn(laufliste).when(wk).getLauflisteOW();
        when(wk.getRegelwerk()).thenReturn(mock(Regelwerk.class));

        printer.checkMeldungen(wk, REASON_LOAD_WK);

        assertTrue(Buttons.button(printer, "Preview").isEnabled());
        assertTrue(Buttons.button(printer, "Export").isEnabled());
    }

    @Test
    void exportIstOhneLaeufeGesperrt() {
        printer.checkMeldungen(einzelwertung(), REASON_LOAD_WK);

        assertTrue(Buttons.button(printer, "Preview").isEnabled());
        assertFalse(Buttons.button(printer, "Export").isEnabled());
    }

    static EinzelWettkampf einzelwertung() {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1), new Disziplin("B", 1, 50, 1) };
        Altersklasse ak = new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
        ak.setEinzelwertung(true);
        Regelwerk regelwerk = new Regelwerk(1, true, "");
        regelwerk.setAk(0, ak);
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.addSchwimmer(wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "DLRG Musterstadt", 0, ""));
        return wk;
    }
}
