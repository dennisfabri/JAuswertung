package de.df.jauswertung.gui.plugins.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.zielrichterentscheid.MZielrichterentscheidPlugin;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jauswertung.util.ergebnis.FormelILSOutdoor;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

/**
 * The time input ("Zeiteingabe") and the heat input ("Laufeingabe") share {@code TimeInputListener}, but each panel
 * stores the input on its own. The same keystrokes in a row of the time input and in a lane of the heat input must
 * leave the same time, penalties, field text and events behind.
 */
class ZeiteingabeComparisonTest {

    private static final int LANES = 4;

    private Thread.UncaughtExceptionHandler previousHandler;
    private final List<String> edtErrors = new ArrayList<>();

    record Scenario(String name, String formel, int row, int discipline, int storedTime, boolean storedPenalty,
            List<String> inputs) {

        @Override
        public String toString() {
            return name + " (row " + row + ", discipline " + discipline + ")";
        }
    }

    record Outcome(int time, String penalties, String text, List<String> events, List<String> errors) {
    }

    static Stream<Scenario> scenarios() {
        List<Scenario> scenarios = new ArrayList<>();
        int[][] positions = { { 0, 0 }, { 1, 0 }, { 0, 1 }, { 1, 1 }, { 3, 0 } };
        for (int[] p : positions) {
            int row = p[0];
            int discipline = p[1];
            scenarios.add(new Scenario("time", FormelILS.ID, row, discipline, 0, false, List.of("10000")));
            scenarios.add(new Scenario("invalid time", FormelILS.ID, row, discipline, 0, false, List.of("17064")));
            scenarios.add(new Scenario("cleared time", FormelILS.ID, row, discipline, 0, false, List.of("10000", "")));
            scenarios.add(new Scenario("rank", FormelILSOutdoor.ID, row, discipline, 0, false, List.of("3")));
            for (String letter : List.of("d", "w", "n", "f", "#")) {
                scenarios.add(new Scenario(letter, FormelILS.ID, row, discipline, 0, false, List.of(letter)));
                scenarios.add(new Scenario(letter + " after typed time", FormelILS.ID, row, discipline, 0, false,
                        List.of("10000", "+" + letter)));
                scenarios.add(new Scenario(letter + " after stored time", FormelILS.ID, row, discipline, 6000, false,
                        List.of("+" + letter)));
                scenarios.add(new Scenario(letter + " after stored time and penalty", FormelILS.ID, row, discipline,
                        6000, true, List.of("+" + letter)));
            }
            scenarios.add(new Scenario("time after stored time", FormelILS.ID, row, discipline, 6000, true,
                    List.of("13050")));
        }
        return scenarios.stream();
    }

    @BeforeEach
    void catchEdtErrors() throws Exception {
        onEdt(() -> {
            previousHandler = Thread.currentThread().getUncaughtExceptionHandler();
            Thread.currentThread().setUncaughtExceptionHandler((_, e) -> edtErrors.add(e.getClass().getSimpleName()));
        });
    }

    @AfterEach
    void restoreHandler() throws Exception {
        onEdt(() -> Thread.currentThread().setUncaughtExceptionHandler(previousHandler));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void dieZeiteingabeVerhaeltSichWieDieLaufeingabe(Scenario scenario) throws Exception {
        Outcome heatInput = run(scenario, this::openHeatInput);
        Outcome timeInput = run(scenario, this::openTimeInput);

        assertEquals(heatInput, timeInput, scenario.toString());
    }

    private Outcome run(Scenario scenario, Function<Competition, JIntegerField> open) throws Exception {
        edtErrors.clear();
        Competition competition = new Competition(scenario);
        JIntegerField[] field = new JIntegerField[1];
        onEdt(() -> field[0] = open.apply(competition));
        flush();
        for (String input : scenario.inputs()) {
            if (input.startsWith("+")) {
                append(field[0], input.substring(1));
            } else {
                onEdt(() -> field[0].setText(input));
            }
            flush();
        }
        Teilnehmer s = competition.schwimmer;
        int d = scenario.discipline();
        String[] text = new String[1];
        onEdt(() -> text[0] = field[0].getText());
        return new Outcome(s.getZeit(d), String.valueOf(s.getStrafen(d)), text[0], events(competition.controller),
                List.copyOf(edtErrors));
    }

    private JIntegerField openHeatInput(Competition competition) {
        PHeatInputPlugin plugin = new PHeatInputPlugin();
        plugin.setController(competition.controller, "test");
        Container panel = plugin.getPanelInfos()[0].getPanel();
        return fields(panel).get(competition.scenario.row());
    }

    private JIntegerField openTimeInput(Competition competition) {
        PTimeInputPlugin plugin = new PTimeInputPlugin();
        plugin.setController(competition.controller, "test");
        Container panel = plugin.getPanelInfos()[0].getPanel();
        boxes(panel).getFirst().setSelectedIndex(competition.scenario.discipline());
        List<JIntegerField> fields = fields(panel);
        fields.get(2 * competition.scenario.row()).setText(String.valueOf(competition.schwimmer.getStartnummer()));
        return fields.get(2 * competition.scenario.row() + 1);
    }

    private static final class Competition {
        final Scenario scenario;
        final Teilnehmer schwimmer;
        final IPluginManager controller;

        Competition(Scenario scenario) {
            this.scenario = scenario;
            Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
            Regelwerk regelwerk = new Regelwerk(1, true, scenario.formel());
            regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
            EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
            wk.setProperty(PropertyConstants.HEATS_LANES, LANES);
            schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
            wk.addSchwimmer(schwimmer);
            schwimmer.setDisciplineChoice(new boolean[] { true, true });
            if (scenario.storedTime() > 0) {
                schwimmer.setZeit(scenario.discipline(), scenario.storedTime());
            }
            if (scenario.storedPenalty()) {
                schwimmer.addStrafe(scenario.discipline(), wk.getStrafen().getWithdraw());
            }
            wk.getLaufliste().add(Integer.MAX_VALUE).setSchwimmer(schwimmer, scenario.discipline(), scenario.row());

            SessionPlugin core = mock(SessionPlugin.class);
            doReturn(wk).when(core).getWettkampf();
            controller = mock(IPluginManager.class);
            doReturn(core).when(controller).getFeature(eq("de.df.jauswertung.core"), anyString());
            Zeiteingaben.provide(core, wk, controller);
            doReturn(mock(MZielrichterentscheidPlugin.class)).when(controller)
                    .getPlugin(eq("de.df.jauswertung.zielrichterentscheid"), anyString());
        }
    }

    private static List<String> events(IPluginManager controller) {
        return mockingDetails(controller).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("sendDataUpdateEvent")).map(i -> {
                    Object[] a = i.getArguments();
                    return a[0] + " " + a[1] + " " + a[3];
                }).toList();
    }

    private static void append(JIntegerField field, String text) throws Exception {
        onEdt(() -> {
            Document document = field.getDocument();
            try {
                document.insertString(document.getLength(), text, null);
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    private static List<JIntegerField> fields(Container container) {
        List<JIntegerField> fields = new ArrayList<>();
        collect(container, JIntegerField.class, fields);
        return fields;
    }

    private static List<JComboBox<?>> boxes(Container container) {
        List<JComboBox<?>> boxes = new ArrayList<>();
        collect(container, JComboBox.class, boxes);
        return boxes;
    }

    @SuppressWarnings("unchecked")
    private static <T> void collect(Container container, Class<?> type, List<T> found) {
        for (Component c : container.getComponents()) {
            if (type.isInstance(c)) {
                found.add((T) c);
            } else if (c instanceof Container inner) {
                collect(inner, type, found);
            }
        }
    }

    private static void flush() throws Exception {
        for (int i = 0; i < 4; i++) {
            onEdt(() -> {
            });
        }
    }

    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }
}
