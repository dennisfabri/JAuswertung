package de.df.jauswertung.gui.plugins.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.JWarnsymbolPanel;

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
}
