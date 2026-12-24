package de.df.jauswertung.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Set;

import javax.swing.JScrollPane;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.gui.plugins.check.ZeitenPrueflistePanel;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.JIntegerField;

/**
 * The check list of times in "Eingabe prüfen": the tabs "Zeiten" and "Meldezeiten" list the swimmers whose time is
 * missing or implausible, per discipline, and take times directly. Times are reported at once, registration times
 * when the window closes.
 */
class PrueflisteE2ETest extends E2ETest {

    private Window frame;

    private void openPruefung() throws Exception {
        open(Testwettkaempfe.ohneLaeufe(directory));
        Set<Window> before = Bediener.windows();
        Bediener.menu(app.window(), I18n.get("CheckInput"));
        frame = Bediener.awaitWindow(before);
        Bediener.waitUntil("the check to finish", () -> !Anwendung.find(liste(1), JIntegerField.class).isEmpty());
    }

    /** 0: registration times, 1: times. */
    private ZeitenPrueflistePanel liste(int index) {
        return Anwendung.find(frame, ZeitenPrueflistePanel.class).get(index);
    }

    private JIntegerField eingabe(int liste, int startnummer) throws Exception {
        JScrollPane disziplin0 = Anwendung.call(() -> Anwendung.find(liste(liste), JScrollPane.class).get(1));
        for (JIntegerField field : Anwendung.call(() -> Anwendung.find(disziplin0, JIntegerField.class))) {
            if (text(next(field, -6)).equals(String.valueOf(startnummer))) {
                return field;
            }
        }
        throw new AssertionError("No row for start number " + startnummer);
    }

    private void zeigeTab(String titel) throws Exception {
        Anwendung.onEdt(() -> {
            javax.swing.JTabbedPane tabs = Anwendung.find(frame, javax.swing.JTabbedPane.class).getFirst();
            tabs.setSelectedIndex(tabs.indexOfTab(titel));
        });
        Bediener.settle();
    }

    private void zeit(int liste, int startnummer, String eingabe) throws Exception {
        Bediener.focus(eingabe(liste, startnummer));
        Bediener.type(eingabe);
    }

    private void schliessen() throws Exception {
        Bediener.click(Anwendung.call(() -> Anwendung.find(frame, javax.swing.JButton.class).stream()
                .filter(b -> I18n.get("Close").equals(b.getText())).reduce((a, b) -> b).orElseThrow()));
        Bediener.waitUntil("the check to close", () -> !frame.isShowing());
        Bediener.activate(app.window());
    }

    private List<Integer> zeiten() throws Exception {
        return List.of(schwimmer(1).getZeit(0), schwimmer(2).getZeit(0));
    }

    @Test
    void eineZeitInDerPrueflisteWirdGespeichert() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Times"));

        zeit(1, 1, "10001");

        assertEquals(6001, schwimmer(1).getZeit(0));
        assertEquals(0, schwimmer(1).getMeldezeit(0));
    }

    @Test
    void eineZeitDerPrueflisteWirdSofortGemeldet() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Times"));
        assertFalse(app.changed());

        zeit(1, 1, "10001");

        assertTrue(app.changed());
    }

    @Test
    void jedeZeitDerPrueflisteIstEinSchrittZumRueckgaengigMachen() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Times"));
        zeit(1, 1, "10001");
        zeit(1, 2, "10002");
        schliessen();

        Bediener.menu(app.window(), I18n.get("Undo"));
        awaitZeiten(List.of(6001, 0));
        Bediener.menu(app.window(), I18n.get("Undo"));
        awaitZeiten(List.of(0, 0));
    }

    private void awaitZeiten(List<Integer> erwartet) throws Exception {
        Bediener.waitUntil("the times " + erwartet, () -> {
            try {
                return zeiten().equals(erwartet);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
    }

    @Test
    void meldezeitenWerdenBeimSchliessenGemeldet() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Meldezeiten"));

        zeit(0, 1, "10001");
        assertFalse(app.changed());
        schliessen();

        assertTrue(app.changed());
    }

    @Test
    void eineZeitSchnellerAlsDerRekordMussBestaetigtWerden() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Times"));
        zeit(1, 1, "5900");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.answer(Bediener.awaitDialog(before), "Nein");

        waitForFocus(eingabe(1, 1));
        assertEquals(5900, schwimmer(1).getZeit(0));
    }

    @Test
    void eineBestaetigteSchnelleZeitBleibt() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Times"));
        zeit(1, 1, "5900");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.answer(Bediener.awaitDialog(before), "Ja");

        waitForFocus(eingabe(1, 2));
        assertEquals(5900, schwimmer(1).getZeit(0));
    }

    @Test
    void eineMeldezeitAendertNichtDieZeit() throws Exception {
        openPruefung();
        zeigeTab(I18n.get("Meldezeiten"));

        zeit(0, 1, "10001");

        assertEquals(6001, schwimmer(1).getMeldezeit(0));
        assertEquals(0, schwimmer(1).getZeit(0));
    }
}
