package de.df.jauswertung.gui.plugins.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.JWarnsymbolPanel;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.Utils;

class JResultsSelectionButtonTest {

    private final IWettkampfProvider ohneWettkampf = new IWettkampfProvider() {
        @Override
        public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
            return null;
        }
    };

    @Test
    void tooltipWarntSolangeDieFreigabeUnvollstaendigIst() throws Exception {
        String[] tooltips = new String[3];
        boolean[] warnung = new boolean[2];

        SwingUtilities.invokeAndWait(() -> {
            JResultsSelectionButton button = new JResultsSelectionButton(ohneWettkampf);
            tooltips[0] = button.getToolTipText();
            button.setFreigabeUnvollstaendig(true);
            tooltips[1] = button.getToolTipText();
            warnung[0] = JWarnsymbolPanel.hatWarnung(button);
            button.setFreigabeUnvollstaendig(false);
            tooltips[2] = button.getToolTipText();
            warnung[1] = JWarnsymbolPanel.hatWarnung(button);
        });

        assertEquals(I18n.getToolTip("DataFilterSelection"), tooltips[0]);
        assertEquals(I18n.getToolTip("DataFilterSelectionIncomplete"), tooltips[1]);
        assertEquals(I18n.getToolTip("DataFilterSelection"), tooltips[2]);
        assertTrue(warnung[0]);
        assertFalse(warnung[1]);
    }

    @Test
    void auswahlUebergehtAltersklassenDieDemWettkampfFehlen() throws Exception {
        EinzelWettkampf zweiAks = wettkampfMitZweiAltersklassen();
        EinzelWettkampf eineAk = Utils.copy(zweiAks);
        eineAk.getRegelwerk().setSize(1);
        AgegroupResultSelection[][] auswahl = new AgegroupResultSelection[1][];

        SwingUtilities.invokeAndWait(() -> {
            JResultsSelectionButton button = new JResultsSelectionButton(new IWettkampfProvider() {
                @SuppressWarnings("unchecked")
                @Override
                public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
                    return (AWettkampf<T>) zweiAks;
                }
            });
            button.updateData();
            auswahl[0] = button.getSelection(eineAk);
        });

        assertEquals(List.of(0, 0), Stream.of(auswahl[0]).map(AgegroupResultSelection::getAk).toList());
    }

    private static EinzelWettkampf wettkampfMitZweiAltersklassen() {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(2, true, FormelDLRG2007.ID);
        for (int x = 0; x < 2; x++) {
            regelwerk.setAk(x, new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, false));
        }
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        for (int x = 0; x < 2; x++) {
            wk.addSchwimmer(wk.createTeilnehmer("", "Name " + x, "Vorname", 2000, false, "Gliederung", x, ""));
        }
        return wk;
    }
}
