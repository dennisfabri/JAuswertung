package de.df.jauswertung.e2e;

import static de.df.jauswertung.e2e.Testwettkaempfe.aresDatei;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.text.JTextComponent;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.gui.plugins.elektronischezeit.sources.Sources;
import de.df.jauswertung.gui.plugins.elektronischezeit.sources.SourcesConfig;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.JIntegerField;

/**
 * The electronic timing window ("Elektronische Zeitnahme") with an Ares file as source. Ares writes milliseconds;
 * heat 1 of the competition matches event 1, heat 1 of the file.
 */
class ElektronischeZeitE2ETest extends E2ETest {

    private Path ares;

    private Window openWindow(long... zeiten) throws Exception {
        ares = aresDatei(directory.resolve("ares.csv"), 1, 1, zeiten);
        return openWindow(ares);
    }

    private Window openWindow(Path quelle) throws Exception {
        SourcesConfig.setSource(Sources.aresfile);
        SourcesConfig.setAresfile(quelle.toString());
        open(Testwettkaempfe.ohneLaeufe(directory));
        Set<Window> before = Bediener.windows();
        Bediener.activate(app.window());

        Bediener.press(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK);

        return Bediener.awaitWindow(before);
    }

    private static AbstractButton knopf(Window window, String text) throws Exception {
        return Anwendung.call(() -> Anwendung.find(window, AbstractButton.class).stream()
                .filter(b -> text.equals(b.getText())).findFirst().orElseThrow());
    }

    private void eintragen(Window window) throws Exception {
        Bediener.click(knopf(window, I18n.get("Enter")));
        Bediener.settle();
    }

    private Dialog eintragenMitFrage(Window window) throws Exception {
        Set<Window> before = Bediener.windows();
        Bediener.click(knopf(window, I18n.get("Enter")));
        return Bediener.awaitDialog(before);
    }

    private static String texte(Window window) throws Exception {
        return Anwendung.call(() -> Stream.concat(
                Anwendung.find(window, JLabel.class).stream().map(JLabel::getText),
                Anwendung.find(window, JTextComponent.class).stream().map(JTextComponent::getText))
                .filter(t -> t != null).reduce("", (a, b) -> a + "\n" + b));
    }

    private List<Integer> zeiten() throws Exception {
        return List.of(schwimmer(1).getZeit(0), schwimmer(2).getZeit(0), schwimmer(3).getZeit(0));
    }

    @Test
    void strgLOeffnetDasFensterUndEscapeSchliesstEs() throws Exception {
        Window window = openWindow(61230, 62340, 63450, 64560);

        assertEquals(I18n.get("ElektronischeZeitnahme"), ((Frame) window).getTitle());
        assertFalse(Anwendung.call(app.window()::isEnabled));
        Bediener.press(KeyEvent.VK_ESCAPE);

        Bediener.waitUntil("the window to close", () -> !window.isShowing());
        assertTrue(Anwendung.call(app.window()::isEnabled));
    }

    @Test
    void eintragenUebernimmtDieZeitenInHundertsteln() throws Exception {
        Window window = openWindow(61230, 62340, 63450, 64560);

        eintragen(window);

        assertEquals(List.of(6123, 6234, 6345), zeiten());
        assertEquals(0, schwimmer(1).getZeit(1));
    }

    @Test
    void enterImFensterTraegtDieZeitenEin() throws Exception {
        openWindow(61230, 62340, 63450, 64560);

        Bediener.press(KeyEvent.VK_ENTER);
        Bediener.settle();

        assertEquals(List.of(6123, 6234, 6345), zeiten());
    }

    @Test
    void schliessenSchliesstDasFenster() throws Exception {
        Window window = openWindow(61230, 62340, 63450, 64560);

        Bediener.click(knopf(window, I18n.get("Close")));

        Bediener.waitUntil("the window to close", () -> !window.isShowing());
        assertTrue(Anwendung.call(app.window()::isEnabled));
    }

    @Test
    void vorhandeneZeitenWerdenNurNachRueckfrageUeberschrieben() throws Exception {
        Window window = openWindow(61230, 62340, 63450, 64560);
        eintragen(window);
        aresDatei(ares, 1, 1, 65000, 66000, 67000, 68000);
        Bediener.click(knopf(window, I18n.get("Update")));
        Bediener.settle();

        Bediener.answer(eintragenMitFrage(window), "Nein");
        assertEquals(List.of(6123, 6234, 6345), zeiten());

        Bediener.answer(eintragenMitFrage(window), "Ja");
        assertEquals(List.of(6500, 6600, 6700), zeiten());
    }

    @Test
    void zeitenSchnellerAlsDerRekordWerdenNurNachRueckfrageEingetragen() throws Exception {
        Window window = openWindow(50000, 62340, 63450, 64560);

        Dialog frage = eintragenMitFrage(window);
        assertTrue(texte(frage).contains(I18n.get("Question.HeatHasLowOrHighTimes")));
        Bediener.answer(frage, "Nein");
        assertEquals(List.of(0, 0, 0), zeiten());

        Bediener.answer(eintragenMitFrage(window), "Ja");
        assertEquals(List.of(5000, 6234, 6345), zeiten());
    }

    @Test
    void einUnvollstaendigerLetzterLaufWirdNurNachRueckfrageEingetragen() throws Exception {
        Window window = openWindow(61230, 62340, 0, 64560);

        Dialog frage = eintragenMitFrage(window);
        assertTrue(texte(frage).contains(I18n.get("Question.HeatMaybeIncomplete")));
        Bediener.answer(frage, "Nein");
        assertEquals(List.of(0, 0, 0), zeiten());

        Bediener.answer(eintragenMitFrage(window), "Ja");
        assertEquals(List.of(6123, 6234, 0), zeiten());
        assertEquals(List.of(app.wettkampf().getStrafen().getNichtAngetreten()), schwimmer(3).getStrafen(0));
    }

    @Test
    void einAndererLaufDerQuelleWirdNurNachRueckfrageEingetragen() throws Exception {
        Window window = openWindow(aresDatei(directory.resolve("ares.csv"), 2, 2, 61230, 62340, 63450, 64560));

        Dialog frage = eintragenMitFrage(window);
        assertTrue(texte(frage).contains(I18n.get("Question.HeatIDsDoNotMatch")));
        Bediener.answer(frage, "Nein");

        assertEquals(List.of(0, 0, 0), zeiten());
    }

    @Test
    void eineFehlendeDateiWirdGemeldet() throws Exception {
        Path fehlt = directory.resolve("fehlt.csv");
        SourcesConfig.setSource(Sources.aresfile);
        SourcesConfig.setAresfile(fehlt.toString());
        open(Testwettkaempfe.ohneLaeufe(directory));
        Set<Window> before = Bediener.windows();
        Bediener.activate(app.window());

        Bediener.press(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK);
        Dialog meldung = Bediener.awaitDialog(before);

        assertTrue(texte(meldung).contains(fehlt.toString()), texte(meldung));
        Bediener.answer(meldung, I18n.get("Close"));
    }

    @Test
    void eineZeitImLaufWirdDirektGespeichert() throws Exception {
        Window window = openWindow(61230, 62340, 63450, 64560);
        List<JIntegerField> bahnen = Anwendung.call(() -> Anwendung.find(window, JIntegerField.class));

        Bediener.focus(bahnen.get(1));
        Bediener.type("10002");

        assertEquals(6002, schwimmer(2).getZeit(0));
    }

    @Test
    void dImLaufDisqualifiziert() throws Exception {
        Window window = openWindow(61230, 62340, 63450, 64560);
        List<JIntegerField> bahnen = Anwendung.call(() -> Anwendung.find(window, JIntegerField.class));

        Bediener.focus(bahnen.get(0));
        Bediener.type("d");

        assertEquals(List.of(Strafe.DISQUALIFIKATION), schwimmer(1).getStrafen(0));
    }
}
