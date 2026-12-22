package de.df.jauswertung.e2e;

import static de.df.jauswertung.e2e.Testwettkaempfe.REKORD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.gui.util.MessagePanel;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.JIntegerField;

/**
 * The time input ("Zeiteneingabe"): rows of start number and time for one discipline.
 */
class ZeiteingabeE2ETest extends E2ETest {

    private JPanel page;
    private List<JIntegerField> fields;

    private void openPage(java.nio.file.Path file) throws Exception {
        open(file);
        app.showPanel(I18n.get("TimeInput"));
        page = app.panel("de.df.jauswertung.Timeinput");
        fields = Anwendung.call(() -> Anwendung.find(page, JIntegerField.class));
        // The rows keep their start numbers when another file is opened; a new test starts with empty rows.
        Anwendung.onEdt(() -> {
            for (int row = 0; row < fields.size() / 2; row++) {
                startnummer(row).setText("");
            }
        });
        Bediener.settle();
    }

    private void openPage() throws Exception {
        openPage(Testwettkaempfe.ohneLaeufe(directory));
    }

    private JIntegerField startnummer(int row) {
        return fields.get(2 * row);
    }

    private JIntegerField eingabe(int row) {
        return fields.get(2 * row + 1);
    }

    private String name(int row) throws Exception {
        return text(next(startnummer(row), 1));
    }

    private String disziplin(int row) throws Exception {
        return text(next(startnummer(row), 4));
    }

    private JLabel strafe(int row) throws Exception {
        return (JLabel) next(eingabe(row), 2);
    }

    private JButton strafenknopf(int row) throws Exception {
        return (JButton) next(eingabe(row), 3);
    }

    private JComboBox<?> combo(int index) throws Exception {
        return Anwendung.call(() -> Anwendung.find(page, JComboBox.class).get(index));
    }

    private List<String> meldungen() throws Exception {
        return Anwendung.call(() -> Anwendung.find(Anwendung.find(page, MessagePanel.class).getFirst(), JLabel.class)
                .stream().filter(Component::isShowing).map(JLabel::getText).filter(t -> !t.isBlank()).toList());
    }

    private void zeile(int row, int startnummer) throws Exception {
        Bediener.focus(startnummer(row));
        Anwendung.onEdt(() -> startnummer(row).setText(""));
        Bediener.type(String.valueOf(startnummer));
    }

    private void zeit(int row, String eingabe) throws Exception {
        Bediener.focus(eingabe(row));
        Bediener.type(eingabe);
    }

    @Test
    void eineStartnummerZeigtDenSchwimmerUndGibtDieEingabeFrei() throws Exception {
        openPage();

        zeile(0, 2);

        assertEquals("Schwimmer2, Vorname", name(0));
        assertEquals("Gliederung2", text(next(startnummer(0), 2)));
        assertEquals("50m Lang A", disziplin(0));
        assertTrue(Anwendung.call(eingabe(0)::isEnabled));
        assertEquals(List.of(I18n.get("Ok")), meldungen());
    }

    @Test
    void eineUnbekannteStartnummerWirdGemeldet() throws Exception {
        openPage();

        zeile(0, 99);

        assertEquals(I18n.get("NotFound"), name(0));
        assertFalse(Anwendung.call(eingabe(0)::isEnabled));
        assertEquals(List.of(I18n.get("ErrorsOccured"), I18n.get("StartnumbersIncorrect")), meldungen());
    }

    @Test
    void eineStartnummerInZweiZeilenWirdGemeldet() throws Exception {
        openPage();
        zeile(0, 1);

        zeile(1, 1);

        assertEquals(I18n.get("AlreadyShown"), name(1));
        assertFalse(Anwendung.call(eingabe(1)::isEnabled));
        assertEquals(List.of(I18n.get("ErrorsOccured"), I18n.get("StartnumbersIncorrect")), meldungen());
    }

    @Test
    void einSchwimmerOhneDieGewaehlteDisziplinWirdGemeldet() throws Exception {
        openPage();
        Bediener.select(combo(0), 1);

        zeile(0, 4);
        zeile(1, 5);

        assertFalse(Anwendung.call(eingabe(0)::isEnabled));
        assertFalse(Anwendung.call(eingabe(1)::isEnabled));
        assertEquals(Set.of(I18n.get("ErrorsOccured"), I18n.get("SwimmerHasLessDisciplines"),
                I18n.get("DoesNotParticipate")), Set.copyOf(meldungen()));
    }

    @Test
    void eineZeitWirdInHundertstelnGespeichert() throws Exception {
        openPage();
        zeile(0, 1);

        zeit(0, "10001");

        assertEquals(6001, schwimmer(1).getZeit(0));
        assertEquals(0, schwimmer(1).getZeit(1));
    }

    @Test
    void dieZeitGehoertZurGewaehltenDisziplin() throws Exception {
        openPage();
        Bediener.select(combo(0), 1);
        zeile(0, 1);

        zeit(0, "10001");

        assertEquals("50m Lang B", disziplin(0));
        assertEquals(0, schwimmer(1).getZeit(0));
        assertEquals(6001, schwimmer(1).getZeit(1));
    }

    @Test
    void eineGespeicherteZeitWirdBeimEintippenDerStartnummerAngezeigt() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "10001");

        zeile(1, 2);
        zeile(0, 3);
        zeile(0, 1);

        assertEquals("10001", Anwendung.call(eingabe(0)::getText));
    }

    @Test
    void eineUngueltigeZeitWirdNichtGespeichert() throws Exception {
        openPage();
        zeile(0, 1);

        zeit(0, "16000");

        assertEquals(0, schwimmer(1).getZeit(0));
    }

    @Test
    void eineGeleerteEingabeLoeschtDieZeit() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "10001");

        Bediener.press(KeyEvent.VK_BACK_SPACE);
        Bediener.press(KeyEvent.VK_END);
        for (int i = 0; i < 5; i++) {
            Bediener.press(KeyEvent.VK_BACK_SPACE);
        }

        assertEquals("", Anwendung.call(eingabe(0)::getText));
        assertEquals(0, schwimmer(1).getZeit(0));
    }

    @Test
    void beiPlatzierungenWirdDerPlatzGespeichert() throws Exception {
        openPage(Testwettkaempfe.platzierungen(directory));
        zeile(0, 1);

        zeit(0, "3");

        assertEquals(3, schwimmer(1).getZeit(0));
    }

    @Test
    void enterSpringtZurNaechstenZeile() throws Exception {
        openPage();
        zeile(0, 1);

        Bediener.press(KeyEvent.VK_ENTER);
        waitForFocus(startnummer(1));
        Bediener.type("2");
        Bediener.press(KeyEvent.VK_RIGHT, KeyEvent.CTRL_DOWN_MASK);
        waitForFocus(eingabe(1));
        Bediener.type("10002");

        assertEquals(6002, schwimmer(2).getZeit(0));
    }

    @Test
    void pfeiltastenWechselnDieZeile() throws Exception {
        openPage();
        zeile(0, 1);
        zeile(1, 2);
        zeit(1, "10002");

        Bediener.press(KeyEvent.VK_UP);
        waitForFocus(eingabe(0));
        Bediener.press(KeyEvent.VK_DOWN);
        waitForFocus(eingabe(1));
        Bediener.press(KeyEvent.VK_LEFT, KeyEvent.CTRL_DOWN_MASK);
        waitForFocus(startnummer(1));
        Bediener.press(KeyEvent.VK_UP);
        waitForFocus(startnummer(0));
    }

    @Test
    void strgEnterLeertDieStartnummernFuerDieNaechstenSchwimmer() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "10001");
        zeile(1, 2);

        Bediener.press(KeyEvent.VK_ENTER, KeyEvent.CTRL_DOWN_MASK);

        waitForFocus(startnummer(0));
        assertEquals("", Anwendung.call(startnummer(0)::getText));
        assertEquals("", Anwendung.call(startnummer(1)::getText));
        assertEquals(6001, schwimmer(1).getZeit(0));
    }

    @Test
    void eineZeitSchnellerAlsDerRekordMussBestaetigtWerden() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "5900");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_ENTER);
        Window warnung = Bediener.awaitDialog(before);
        Bediener.answer(warnung, "Ja");

        assertEquals(5900, schwimmer(1).getZeit(0));
        waitForFocus(startnummer(1));
    }

    @Test
    void eineAbgelehnteSchnelleZeitHaeltDieEingabeAuf() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "5900");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.answer(Bediener.awaitDialog(before), "Nein");

        waitForFocus(eingabe(0));
    }

    @Test
    void eineZeitLangsamerAlsDerRekordBrauchtKeineBestaetigung() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, String.valueOf(10000 + REKORD % 6000 + 1));
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_ENTER);

        waitForFocus(startnummer(1));
        assertEquals(before, Bediener.windows());
    }

    @Test
    void buchstabenVergebenStrafen() throws Exception {
        openPage();
        zeile(0, 1);
        zeile(1, 2);
        zeile(2, 3);

        zeit(0, "d");
        zeit(1, "n");
        zeit(2, "w");

        assertEquals(List.of(Strafe.DISQUALIFIKATION), schwimmer(1).getStrafen(0));
        assertEquals(List.of(app.wettkampf().getStrafen().getNichtAngetreten()), schwimmer(2).getStrafen(0));
        assertEquals(List.of(app.wettkampf().getStrafen().getWithdraw()), schwimmer(3).getStrafen(0));
        assertFalse(text(strafe(0)).isEmpty());
        assertEquals("", Anwendung.call(eingabe(0)::getText));
    }

    @Test
    void fVergibtNichtBeendet() throws Exception {
        openPage();
        zeile(0, 1);

        zeit(0, "f");

        assertEquals(List.of(app.wettkampf().getStrafen().getDidNotFinish()), schwimmer(1).getStrafen(0));
    }

    @Test
    void rauteHinterEinerZeitEntferntDieStrafen() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "d");
        zeit(0, "10001");

        Bediener.press(KeyEvent.VK_END);
        Bediener.type("#");

        assertEquals(List.of(), schwimmer(1).getStrafen(0));
        assertEquals(6001, schwimmer(1).getZeit(0));
        assertEquals("10001", Anwendung.call(eingabe(0)::getText));
        assertTrue(text(strafe(0)).isBlank());
    }

    @Test
    void rauteAufDemStrafenknopfEntferntDieStrafen() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "d");

        Bediener.focus(strafenknopf(0));
        Bediener.type("#");

        assertEquals(List.of(), schwimmer(1).getStrafen(0));
    }

    @Test
    void plusUndMinusAufDemStrafenknopfWechselnDieZeile() throws Exception {
        openPage();
        zeile(1, 1);

        Bediener.focus(strafenknopf(1));
        Bediener.type("+");
        waitForFocus(startnummer(2));
        Bediener.focus(strafenknopf(1));
        Bediener.type("-");
        waitForFocus(startnummer(0));
    }

    @Test
    void mOeffnetDenMittelwerteditor() throws Exception {
        openPage();
        zeile(0, 1);
        Set<Window> before = Bediener.windows();

        zeit(0, "m");
        Window editor = Bediener.awaitDialog(before);
        Bediener.type("10001");
        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.type("10010");
        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.type("10002");
        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.waitUntil("the editor to close", () -> !editor.isShowing());
        Bediener.returnFocus(editor);

        assertEquals(6002, schwimmer(1).getZeit(0));
        Bediener.waitUntil("the time in the row", () -> "10002".equals(eingabe(0).getText()));
    }

    @Test
    void pOeffnetDieStrafpunkteeingabe() throws Exception {
        assertDialog("p", I18n.get("PenaltyPointsInput"));
    }

    @Test
    void cOeffnetDieStrafeneingabeNachCode() throws Exception {
        assertDialog("c", I18n.get("PenaltyCodeInput"));
    }

    private void assertDialog(String key, String title) throws Exception {
        openPage();
        zeile(0, 1);
        Set<Window> before = Bediener.windows();

        zeit(0, key);
        java.awt.Dialog dialog = Bediener.awaitDialog(before);

        assertEquals(title, dialog.getTitle());
        Bediener.press(KeyEvent.VK_ESCAPE);
        Bediener.waitUntil("the dialog to close", () -> !dialog.isShowing());
        Bediener.returnFocus(dialog);
    }

    @Test
    void derStrafenknopfOeffnetDenStrafeneditor() throws Exception {
        openPage();
        zeile(0, 1);
        Set<Window> before = Bediener.windows();

        Bediener.click(strafenknopf(0));
        Window editor = Bediener.awaitWindow(before);

        assertEquals(I18n.get("PenaltyEditor"), ((java.awt.Frame) editor).getTitle());
        Bediener.press(KeyEvent.VK_ESCAPE);
        Bediener.waitUntil("the editor to close", () -> !editor.isShowing());
    }

    @Test
    void dieAnzahlBestimmtDieZeilen() throws Exception {
        openPage();
        int before = fields.size();

        Bediener.select(combo(1), 1);

        int after = Anwendung.call(() -> Anwendung.find(page, JIntegerField.class).size());
        assertEquals(5, before / 2);
        assertEquals(10, after / 2);
    }

    @Test
    void eineEingegebeneZeitLaesstSichRueckgaengigMachen() throws Exception {
        openPage();
        zeile(0, 1);
        zeit(0, "10001");

        Bediener.menu(app.window(), I18n.get("Undo"));

        Bediener.waitUntil("the time to be undone", () -> {
            try {
                return schwimmer(1).getZeit(0) == 0;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
    }

    @Test
    void beiWettkaempfenMitLaeufenIstDieSeiteGesperrt() throws Exception {
        openPage(Testwettkaempfe.mitLaeufen(directory));

        assertFalse(Anwendung.call(page::isEnabled));
    }
}
