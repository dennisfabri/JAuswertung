package de.df.jauswertung.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Frame;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.Zielrichterentscheid;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.JTransparentButton;
import de.df.jutils.i18n.util.JUtilsI18n;

/**
 * The heat input ("Laufeingabe"): one heat at a time, one time per lane.
 */
class LaufeingabeE2ETest extends E2ETest {

    private JPanel page;
    private List<JIntegerField> bahnen;

    private void openPage(Path file) throws Exception {
        open(file);
        app.showPanel(I18n.get(I18n.get("HeatResultInput")));
        page = app.panel("de.df.jauswertung.heatinput");
        bahnen = Anwendung.call(() -> Anwendung.find(page, JIntegerField.class));
        // The page keeps the selected heat when another file is opened.
        if (laufIndex() != 0) {
            Bediener.select(lauf(), 0);
        }
    }

    private void openPage() throws Exception {
        openPage(Testwettkaempfe.ohneLaeufe(directory));
    }

    private JIntegerField bahn(int nummer) {
        return bahnen.get(nummer - 1);
    }

    private String name(int bahn) throws Exception {
        return text(next(bahn(bahn), -5));
    }

    private JButton strafenknopf(int bahn) throws Exception {
        return (JButton) next(bahn(bahn), 3);
    }

    private JComboBox<?> lauf() throws Exception {
        return Anwendung.call(() -> Anwendung.find(page, JComboBox.class).getFirst());
    }

    private int laufIndex() throws Exception {
        JComboBox<?> lauf = lauf();
        return Anwendung.call(lauf::getSelectedIndex);
    }

    private JButton knopf(String text) throws Exception {
        return Anwendung.call(() -> Anwendung.find(page, JButton.class).stream()
                .filter(b -> text.equals(b.getText())).findFirst().orElseThrow());
    }

    private void zeit(int bahn, String eingabe) throws Exception {
        Bediener.focus(bahn(bahn));
        Bediener.type(eingabe);
    }

    private void awaitLauf(int index) throws Exception {
        JComboBox<?> lauf = lauf();
        Bediener.waitUntil("heat " + (index + 1), () -> lauf.getSelectedIndex() == index);
    }

    private int zeitVon(int startnummer, int disziplin) throws Exception {
        return schwimmer(startnummer).getZeit(disziplin);
    }

    @Test
    void derLaufZeigtDieSchwimmerAufIhrenBahnen() throws Exception {
        openPage();

        assertEquals(Testwettkaempfe.BAHNEN, bahnen.size());
        assertEquals("Schwimmer1, Vorname", name(1));
        assertEquals("Schwimmer3, Vorname", name(3));
        assertTrue(Anwendung.call(bahn(3)::isEnabled));
        assertFalse(Anwendung.call(bahn(4)::isEnabled));
    }

    @Test
    void eineZeitWirdFuerDieDisziplinDesLaufsGespeichert() throws Exception {
        openPage();

        zeit(2, "10002");

        assertEquals(6002, zeitVon(2, 0));
        assertEquals(0, zeitVon(2, 1));
    }

    @Test
    void imZweitenLaufGehoertDieZeitZurZweitenDisziplin() throws Exception {
        openPage();
        Bediener.select(lauf(), 1);

        zeit(1, "10001");

        assertEquals(0, zeitVon(1, 0));
        assertEquals(6001, zeitVon(1, 1));
    }

    @Test
    void eineGespeicherteZeitWirdBeimWechselDesLaufsAngezeigt() throws Exception {
        openPage();
        zeit(1, "10001");

        Bediener.select(lauf(), 1);
        Bediener.select(lauf(), 0);

        assertEquals("10001", Anwendung.call(bahn(1)::getText));
    }

    @Test
    void enterUndPfeiltastenWechselnDieBahn() throws Exception {
        openPage();
        Bediener.focus(bahn(1));

        Bediener.press(KeyEvent.VK_ENTER);
        waitForFocus(bahn(2));
        Bediener.press(KeyEvent.VK_DOWN);
        waitForFocus(bahn(3));
        Bediener.press(KeyEvent.VK_UP);
        waitForFocus(bahn(2));
    }

    @Test
    void bildRunterUndBildHochWechselnDenLauf() throws Exception {
        openPage();
        Bediener.focus(bahn(2));

        Bediener.press(KeyEvent.VK_PAGE_DOWN);
        awaitLauf(1);
        waitForFocus(bahn(1));
        Bediener.press(KeyEvent.VK_PAGE_UP);
        awaitLauf(0);
    }

    @Test
    void strgEnterUndStrgHochWechselnDenLauf() throws Exception {
        openPage();
        Bediener.focus(bahn(1));

        Bediener.press(KeyEvent.VK_ENTER, KeyEvent.CTRL_DOWN_MASK);
        awaitLauf(1);
        waitForFocus(bahn(1));
        Bediener.press(KeyEvent.VK_UP, KeyEvent.CTRL_DOWN_MASK);
        awaitLauf(0);
    }

    @Test
    void pfeilRunterAufDerLetztenBahnWechseltInDenNaechstenLauf() throws Exception {
        openPage();
        Bediener.focus(bahn(3));

        Bediener.press(KeyEvent.VK_DOWN);

        awaitLauf(1);
        waitForFocus(bahn(1));
    }

    @Test
    void dieKnoepfeNebenDemLaufWechselnDenLauf() throws Exception {
        openPage();
        JComboBox<?> lauf = lauf();

        Bediener.click((JButton) next(lauf, 1));
        awaitLauf(1);
        Bediener.click((JButton) next(lauf, -1));
        awaitLauf(0);
    }

    @Test
    void enterAufDerLetztenBahnZeigtDenZieleinlaufUndWeiterGehtZumNaechstenLauf() throws Exception {
        openPage();
        zeit(1, "10001");
        zeit(2, "10002");
        zeit(3, "10003");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_ENTER);
        java.awt.Dialog zieleinlauf = Bediener.awaitDialog(before);
        assertEquals(I18n.get("Zieleinlauf"), zieleinlauf.getTitle());
        Bediener.answer(zieleinlauf, I18n.get("Next"));

        awaitLauf(1);
        assertEquals(6003, zeitVon(3, 0));
    }

    @Test
    void ohneAlleZeitenZeigtEnterAufDerLetztenBahnKeinenZieleinlauf() throws Exception {
        openPage();
        zeit(1, "10001");
        Set<Window> before = Bediener.windows();

        Bediener.focus(bahn(3));
        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.settle();

        assertEquals(before, Bediener.windows());
        assertEquals(0, laufIndex());
    }

    @Test
    void derZieleinlaufKnopfZeigtDenZieleinlauf() throws Exception {
        openPage();
        zeit(1, "10001");
        zeit(2, "10002");
        zeit(3, "10003");
        Set<Window> before = Bediener.windows();

        Bediener.click(knopf(I18n.get("CheckZieleinlauf")));
        java.awt.Dialog zieleinlauf = Bediener.awaitDialog(before);
        Bediener.answer(zieleinlauf, I18n.get("Close"));

        assertEquals(0, laufIndex());
    }

    @Test
    void eineZeitSchnellerAlsDerRekordHaeltDenLaufWechselAuf() throws Exception {
        openPage();
        zeit(1, "5900");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_PAGE_DOWN);
        Bediener.answer(Bediener.awaitDialog(before), "Nein");

        assertEquals(0, laufIndex());
        assertEquals(5900, zeitVon(1, 0));
    }

    @Test
    void eineBestaetigteSchnelleZeitErlaubtDenLaufWechsel() throws Exception {
        openPage();
        zeit(1, "5900");
        Set<Window> before = Bediener.windows();

        Bediener.press(KeyEvent.VK_PAGE_DOWN);
        Bediener.answer(Bediener.awaitDialog(before), "Ja");

        awaitLauf(1);
        assertEquals(5900, zeitVon(1, 0));
    }

    @Test
    void buchstabenVergebenStrafenUndRauteEntferntSie() throws Exception {
        openPage();

        zeit(1, "d");
        zeit(2, "n");
        assertEquals(List.of(Strafe.DISQUALIFIKATION), schwimmer(1).getStrafen(0));
        assertEquals(List.of(app.wettkampf().getStrafen().getNichtAngetreten()), schwimmer(2).getStrafen(0));

        zeit(1, "#");
        assertEquals(List.of(), schwimmer(1).getStrafen(0));
    }

    @Test
    void mOeffnetDenMittelwerteditorUndGehtZurNaechstenBahn() throws Exception {
        openPage();
        Set<Window> before = Bediener.windows();

        zeit(1, "m");
        Window editor = Bediener.awaitDialog(before);
        for (String eingabe : List.of("10001", "10010", "10002")) {
            Bediener.type(eingabe);
            Bediener.press(KeyEvent.VK_ENTER);
        }
        Bediener.waitUntil("the editor to close", () -> !editor.isShowing());
        Bediener.returnFocus(editor);

        assertEquals(6002, zeitVon(1, 0));
        waitForFocus(bahn(2));
    }

    @Test
    void derStrafenknopfOeffnetDenStrafeneditor() throws Exception {
        openPage();
        Set<Window> before = Bediener.windows();

        Bediener.click(strafenknopf(1));
        Window editor = Bediener.awaitWindow(before);

        assertEquals(I18n.get("PenaltyEditor"), ((Frame) editor).getTitle());
        Bediener.press(KeyEvent.VK_ESCAPE);
        Bediener.waitUntil("the editor to close", () -> !editor.isShowing());
    }

    @Test
    void beiFinalsGehoertDieZeitZurRunde() throws Exception {
        openPage(Testwettkaempfe.mitLaeufen(directory));

        zeit(2, "10002");

        assertEquals("Schwimmer2, Vorname", name(2));
        assertEquals(6002, schwimmer(2).getZeit(Testwettkaempfe.rundenId()));
        assertEquals(0, zeitVon(2, 0));
    }

    private Window zielrichterentscheide() throws Exception {
        Set<Window> before = Bediener.windows();
        Bediener.click(knopf(I18n.get("Zielrichterentscheid")));
        return Bediener.awaitWindow(before);
    }

    private static JButton hinzufuegen(Window frame) throws Exception {
        return Anwendung.call(() -> Anwendung.find(frame, JTransparentButton.class).getFirst());
    }

    private static void hinzufuegenUndWaehlen(Window frame) throws Exception {
        Set<Window> before = Bediener.windows();
        Bediener.click(hinzufuegen(frame));
        java.awt.Dialog auswahl = Bediener.awaitDialog(before);
        assertEquals(I18n.get("Add"), auswahl.getTitle());
        Bediener.answer(auswahl, I18n.get("Ok"));
    }

    private List<List<Integer>> gespeicherteZielrichterentscheide() throws Exception {
        List<? extends Zielrichterentscheid<?>> zes = app.wettkampf().getZielrichterentscheide();
        return zes.stream().map(ze -> ze.getSchwimmer().stream().map(ASchwimmer::getStartnummer).sorted().toList())
                .toList();
    }

    @Test
    void einZielrichterentscheidFuerGleicheZeitenWirdGespeichert() throws Exception {
        openPage();
        zeit(1, "10001");
        zeit(2, "10001");
        zeit(3, "10003");

        Window frame = zielrichterentscheide();
        assertEquals(I18n.get("Zielrichterentscheid"), ((Frame) frame).getTitle());
        hinzufuegenUndWaehlen(frame);
        assertFalse(Anwendung.call(hinzufuegen(frame)::isEnabled));
        Bediener.answer(frame, JUtilsI18n.get("Ok"));

        assertEquals(List.of(List.of(1, 2)), gespeicherteZielrichterentscheide());
        assertTrue(Anwendung.call(app.window()::isEnabled));
    }

    @Test
    void einAbgebrochenerZielrichterentscheidWirdNichtGespeichert() throws Exception {
        openPage();
        zeit(1, "10001");
        zeit(2, "10001");

        Window frame = zielrichterentscheide();
        hinzufuegenUndWaehlen(frame);
        Bediener.answer(frame, JUtilsI18n.get("Cancel"));

        assertEquals(List.of(), gespeicherteZielrichterentscheide());
    }

    @Test
    void ohneGleicheZeitenGibtEsNichtsZuEntscheiden() throws Exception {
        openPage();
        zeit(1, "10001");
        zeit(2, "10002");

        Window frame = zielrichterentscheide();

        assertFalse(Anwendung.call(hinzufuegen(frame)::isEnabled));
        Bediener.answer(frame, JUtilsI18n.get("Close"));
    }

    @Test
    void einUngueltigGewordenerZielrichterentscheidWirdVorDemOeffnenEntfernt() throws Exception {
        openPage();
        zeit(1, "10001");
        zeit(2, "10001");
        Window frame = zielrichterentscheide();
        hinzufuegenUndWaehlen(frame);
        Bediener.answer(frame, JUtilsI18n.get("Ok"));
        zeit(2, "10002");
        Set<Window> before = Bediener.windows();

        Bediener.click(knopf(I18n.get("Zielrichterentscheid")));
        java.awt.Dialog pruefung = Bediener.awaitDialog(before);
        assertEquals(I18n.get("Zielrichterentscheid"), pruefung.getTitle());
        Bediener.answer(pruefung, I18n.get("Ok"));
        Window neu = Bediener.awaitWindow(before);

        assertEquals(List.of(), gespeicherteZielrichterentscheide());
        Bediener.answer(neu, JUtilsI18n.get("Close"));
    }
}
