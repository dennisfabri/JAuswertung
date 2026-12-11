package de.df.jauswertung.gui.plugins.heatsow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mockConstruction;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.print.SprecherlistePrintable;
import de.df.jauswertung.util.ergebnis.FormelILS;

class JOWHeatsPluginTest {

    private static final int SHOW_NOTES = 4;

    @Test
    void poolListsContainOneRefereeListWithAndOneWithoutNotes() {
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());

        List<Object> notes = new ArrayList<>();
        try (MockedConstruction<SprecherlistePrintable> lists = mockConstruction(SprecherlistePrintable.class,
                (list, context) -> notes.add(context.arguments().get(SHOW_NOTES)))) {
            JOWHeatsPlugin.poolLists(wk);
        }

        assertEquals(List.of(true, false, false), notes);
    }
}
