package de.df.jauswertung.gui.plugins.heats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.gui.JCollapsiblePanel;

class JLauflisteBearbeitenTest {

    private static final String WINDOW_STATE = "jauswertung/uistate/windows/" + JLauflisteBearbeiten.class.getName();

    private boolean windowStateExisted;
    private JLauflisteBearbeiten<Teilnehmer> fenster;

    @BeforeEach
    void setUp() throws BackingStoreException {
        assumeFalse(GraphicsEnvironment.isHeadless());
        windowStateExisted = Preferences.userRoot().nodeExists(WINDOW_STATE);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (fenster != null) {
            SwingUtilities.invokeAndWait(fenster::dispose);
        }
        if (!windowStateExisted && Preferences.userRoot().nodeExists(WINDOW_STATE)) {
            Preferences.userRoot().node(WINDOW_STATE).removeNode();
        }
    }

    @Test
    void informationBehaeltSeineHoeheWennDieLauflisteNichtInsFensterPasst() throws Exception {
        EinzelWettkampf wk = wettkampfMitVielenLaeufen();

        SwingUtilities.invokeAndWait(() -> {
            fenster = new JLauflisteBearbeiten<>(null, wk, false, f -> {
            });
            fenster.setExtendedState(java.awt.Frame.NORMAL);
            fenster.setSize(800, 600);
            fenster.validate();
        });

        SwingUtilities.invokeAndWait(() -> {
            JTable tabelle = find(fenster, JTable.class);
            assertTrue(tabelle.getPreferredSize().height > fenster.getHeight());

            JCollapsiblePanel information = find(fenster, JCollapsiblePanel.class);
            assertEquals(information.getPreferredSize().height, information.getHeight());
        });
    }

    private static EinzelWettkampf wettkampfMitVielenLaeufen() {
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, 4);
        for (int x = 0; x < 200; x++) {
            wk.addSchwimmer(wk.createTeilnehmer("", "Name " + x, "Vorname", 2010, x % 2 == 0, "Gliederung", 0, ""));
        }
        wk.getLaufliste().erzeugen(1);
        return wk;
    }

    private static <C extends Component> C find(Container root, Class<C> type) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) {
                return type.cast(c);
            }
            if (c instanceof Container container) {
                C found = find(container, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
