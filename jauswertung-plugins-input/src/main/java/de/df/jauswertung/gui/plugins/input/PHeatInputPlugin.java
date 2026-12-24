package de.df.jauswertung.gui.plugins.input;

import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;
import de.df.jauswertung.core.events.UpdateEventConstants;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.laufliste.OWLauf;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.gui.plugins.editor.FEditorPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.zielrichterentscheid.MZielrichterentscheidPlugin;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.TimeWarnings;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.JGlassPanel;
import de.df.jutils.gui.JIcon;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.JIntegerField.Validator;
import de.df.jutils.gui.JTimeField;
import de.df.jutils.gui.JTransparentButton;
import de.df.jutils.gui.border.BorderUtils;
import de.df.jutils.gui.layout.CenterLayout;
import de.df.jutils.gui.layout.FormLayoutUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.ANullPlugin;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.PanelInfo;
import de.df.jutils.plugin.UpdateEvent;
import lombok.extern.slf4j.Slf4j;
import net.miginfocom.swing.MigLayout;

@Slf4j
public class PHeatInputPlugin extends ANullPlugin {

    private static final String INPUT = I18n.get("HeatResultInput");

    private JGlassPanel<JPanel> main = null;

    private JPanel heatPanel = null;
    private JButton next = null;
    private JButton previous = null;
    private JComboBox<String> heat = null;
    private JLabel discipline = null;
    private JLabel agegroup = null;

    private JLabel[] names = null;
    private JLabel[] organisations = null;
    private JLabel[] agegroups = null;
    private JLabel[] startnumbers = null;
    private JIcon[] icons = null;
    private JIntegerField[] inputs = null;
    private JTimeField[] times = null;
    private JLabel[] penaltiestext = null;
    private JButton[] penalties = null;
    private SessionedDocumentListener[] dl = null;
    private HighPointsListener[] fl = null;

    private JButton zieleinlauf = null;
    private JButton zielrichterentscheid = null;

    private NextHeatListener nextHeatListener = null;

    private boolean byTimes = true;

    private IPluginManager controller = null;
    private SessionPlugin core = null;
    private FEditorPlugin editor = null;
    private MZielrichterentscheidPlugin zeplugin = null;
    private LaufeingabePresenter presenter = null;

    private void createPanel() {
        nextHeatListener = new NextHeatListener();

        main = new JGlassPanel<>(initPanel());
        main.setName(INPUT);

        JPanel info = new JPanel();
        info.setName("Info");
        info.setBorder(BorderUtils.createLabeledBorder(I18n.get("Information")));
        info.add(new JLabel(I18n.get("HeatInputInfo")));

        JPanel glass = main.getGlassPanel();
        glass.setLayout(new CenterLayout());
        glass.add(info);

        main.setEnabled(false);
    }

    private JPanel initPanel() {
        next = new JTransparentButton(IconManager.getSmallIcon("next"));
        next.setToolTipText(I18n.getToolTip("GotoNextHeat"));
        next.addActionListener(arg0 -> {
            int index = heat.getSelectedIndex();
            if ((index < 0) && (heat.getItemCount() > 0)) {
                heat.setSelectedIndex(0);
                return;
            }
            index++;
            if (heat.getItemCount() > index) {
                heat.setSelectedIndex(index);
            }
        });
        previous = new JTransparentButton(IconManager.getSmallIcon("previous"));
        previous.setToolTipText(I18n.getToolTip("GotoPreviousHeat"));
        previous.addActionListener(arg0 -> {
            int index = heat.getSelectedIndex();
            if ((index < 0) && (heat.getItemCount() > 0)) {
                heat.setSelectedIndex(0);
                return;
            }
            index--;
            if (0 <= index) {
                heat.setSelectedIndex(index);
            }
        });
        heat = new JComboBox<>();
        heat.setToolTipText(I18n.getToolTip("SelectHeat"));
        heat.addActionListener(new HeatActionListener());
        heat.addKeyListener(new KeyListener() {

            @Override
            public void keyTyped(KeyEvent arg0) {
                keyPressed(arg0);
            }

            @Override
            public void keyReleased(KeyEvent arg0) {
                keyPressed(arg0);
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    for (JIntegerField input : inputs) {
                        if (input.isEnabled()) {
                            EDTUtils.requestFocus(controller.getWindow(), input);
                            break;
                        }
                    }
                }
            }
        });
        agegroup = new JLabel();
        discipline = new JLabel();

        zieleinlauf = new JButton(I18n.get("CheckZieleinlauf"));
        zieleinlauf.addActionListener(e -> zeigeZieleinlauf());

        zielrichterentscheid = new JButton(I18n.get("Zielrichterentscheid"));
        zielrichterentscheid.addActionListener(e -> zeplugin.showZielrichterentscheid());

        String disciplinePart = "4dlu,left:default:grow,4dlu,";
        String agegroupPart = "center:default:grow,4dlu,";
        String heatPart = "right:default:grow,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu";

        FormLayout layout = new FormLayout(disciplinePart + agegroupPart + heatPart,
                                           FormLayoutUtils.createLayoutString(2));

        layout.setColumnGroup(2, 4, 6);

        JPanel top = new JPanel(layout);
        top.setBorder(BorderUtils.createLabeledBorder(I18n.get("Overview")));
        top.add(agegroup, CC.xy(2, 2));
        top.add(discipline, CC.xy(4, 2));

        top.add(new JLabel(I18n.get("Heat")), CC.xy(6, 2));
        top.add(previous, CC.xy(8, 2));
        top.add(heat, CC.xy(10, 2));
        top.add(next, CC.xy(12, 2));

        top.add(getButtons(), CC.xyw(2, 4, 11, "fill,fill"));

        heatPanel = new JPanel();
        heatPanel.setBorder(BorderUtils.createLabeledBorder(I18n.get("Heat")));

        layout = new FormLayout("4dlu,fill:default:grow,4dlu", "4dlu,fill:default,4dlu,fill:default,4dlu");

        JPanel innerPanel = new JPanel(layout);
        innerPanel.add(top, CC.xy(2, 2));
        innerPanel.add(heatPanel, CC.xy(2, 4));

        JPanel panel = new JPanel(new MigLayout("", "[fill, grow, ::1200lp]", "[fill]"));
        panel.add(innerPanel);

        return panel;
    }

    private JPanel getButtons() {
        FormLayout layout = new FormLayout("0dlu:grow,fill:default,4dlu,fill:default,0dlu", "0dlu,fill:default,0dlu");
        JPanel p = new JPanel(layout);
        p.add(zielrichterentscheid, CC.xy(2, 2));
        p.add(zieleinlauf, CC.xy(4, 2));
        return p;
    }

    @Override
    public void setController(IPluginManager c, String uid) {
        controller = c;
        core = (SessionPlugin) controller.getFeature("de.df.jauswertung.core", uid);
        editor = (FEditorPlugin) controller.getFeature("de.df.jauswertung.editor", uid);
        zeplugin = (MZielrichterentscheidPlugin) controller.getPlugin("de.df.jauswertung.zielrichterentscheid", uid);
        presenter = new LaufeingabePresenter(core::getWettkampf, core.createZeiteingabeService(this),
                () -> zeplugin.isZielrichterentscheidEnabled());
        presenter.setView(new LaufeingabePanel());
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        if (main == null) {
            return;
        }
        if (due.isSource(this)) {
            return;
        }
        presenter.aktualisiere(due.getChangeReason());
    }

    @Override
    public PanelInfo[] getPanelInfos() {
        return new PanelInfo[]{new PanelInfo(I18n.get(INPUT), IconManager.getBigIcon("heatinput"), 350) {
            @Override
            public JPanel getPanelI() {
                if (main == null) {
                    createPanel();
                    dataUpdated(new UpdateEvent("Init", UpdateEventConstants.REASON_EVERYTHING_CHANGED, null));
                }
                return main;
            }
        }};
    }

    private int currentLane() {
        for (int x = 0; x < inputs.length; x++) {
            if (inputs[x].hasFocus()) {
                return x;
            }
            if (penalties[x].hasFocus()) {
                return x;
            }
        }
        return 0;
    }

    boolean nextLane() {
        return nextLane(false);
    }

    boolean nextLane(boolean switchheat) {
        return hasNextLane(currentLane(), switchheat);
    }

    void previousLane() {
        previousLane(currentLane());
    }

    boolean hasNextLane(int index, boolean switchheat) {
        int i = index;

        index++;
        while ((index < inputs.length) && (!inputs[index].isEnabled())) {
            index++;
        }
        if (index < inputs.length) {
            JIntegerField input = inputs[index];
            EDTUtils.requestFocus(controller.getWindow(), input);
            return true;
        }

        if (switchheat) {
            if (fl[i].checkTime()) {
                nextHeat();
            }
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
        return false;
    }

    void previousLane(int index) {
        int previousLaneIndex = getPreviousLaneIndex(index);
        boolean hasPreviousLane = previousLaneIndex >= 0;

        if (hasPreviousLane) {
            JIntegerField input = inputs[previousLaneIndex];
            EDTUtils.requestFocus(controller.getWindow(), input);
        } else if (fl[index].checkTime()) {
            previousHeat(false);
        }
    }

    private int getPreviousLaneIndex(int index) {
        int previousLaneIndex = index;
        do {
            previousLaneIndex--;
        } while ((previousLaneIndex >= 0) && (!inputs[previousLaneIndex].isEnabled()));
        return previousLaneIndex;
    }

    private synchronized void clearInput(int x) {
        if (!"".equals(inputs[x].getText())) {
            inputs[x].getDocument().removeDocumentListener(dl[x]);
            inputs[x].setText("");
            dl[x].updateWith("");
            inputs[x].getDocument().addDocumentListener(dl[x]);
        }
    }

    private synchronized void setTime(int x, int value) {
        if ((!inputs[x].isValidInt()) || (Math.abs(value - inputs[x].getDouble()) > 0.005)) {
            inputs[x].getDocument().removeDocumentListener(dl[x]);
            if (byTimes) {
                times[x].setTimeAsInt(value);
            } else {
                inputs[x].setInt(value);
            }
            dl[x].updateWith(inputs[x].getText());
            inputs[x].getDocument().addDocumentListener(dl[x]);
        }
    }

    private final class LaufeingabePanel implements LaufeingabeView {

        @Override
        public int getLauf() {
            return heat.getSelectedIndex();
        }

        @Override
        public int getLaufanzahl() {
            return heat.getItemCount();
        }

        @Override
        public int getZeit(int bahn) {
            return byTimes ? times[bahn].getTimeAsInt() : inputs[bahn].getInt();
        }

        @Override
        public void setAktiv(boolean aktiv) {
            EDTUtils.setEnabled(main, aktiv);
        }

        @Override
        public void zeigeBahnen(int anzahl, boolean nachZeiten, String sortierung) {
            byTimes = nachZeiten;
            heatPanel.removeAll();
            FormLayout layout;
            if (byTimes) {
                layout = new FormLayout(
                        "4dlu,fill:default,4dlu,fill:default:grow,4dlu,fill:default:grow,4dlu,fill:default:grow,4dlu,fill:default,4dlu,fill:default,"
                                + "4dlu,fill:default,4dlu,center:default,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                        FormLayoutUtils.createLayoutString(anzahl + 1));
                layout.setColumnGroups(new int[][]{{14, 16, 18, 20}});
            } else {
                layout = new FormLayout(
                        "4dlu,fill:default,4dlu,fill:default:grow,4dlu,fill:default:grow,4dlu,fill:default:grow,4dlu,fill:default,4dlu,fill:default,"
                                + "0dlu,0dlu,4dlu,center:default,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                        FormLayoutUtils.createLayoutString(anzahl + 1));
                layout.setColumnGroups(new int[][]{{14, 18, 20}});
            }
            FormLayoutUtils.setRowGroups(layout, anzahl + 1);
            heatPanel.setLayout(layout);

            heatPanel.add(new JLabel(sortierung), CC.xy(2, 2, "center,center"));
            heatPanel.add(new JLabel(I18n.get("Name")), CC.xy(4, 2, "center,center"));
            heatPanel.add(new JLabel(I18n.get("Organisation")), CC.xy(6, 2, "center,center"));
            heatPanel.add(new JLabel(I18n.get("AgeGroup")), CC.xy(8, 2, "center,center"));
            heatPanel.add(new JLabel(I18n.get("StartnumberShort")), CC.xy(12, 2, "center,center"));
            heatPanel.add(new JLabel(I18n.get("Input")), CC.xy(14, 2, "center,center"));
            if (byTimes) {
                heatPanel.add(new JLabel(I18n.get("Time")), CC.xy(16, 2, "center,center"));
            }
            heatPanel.add(new JLabel(I18n.get("Penalty")), CC.xy(18, 2, "center,center"));
            heatPanel.add(new JLabel(sortierung), CC.xy(22, 2, "center,center"));

            names = new JLabel[anzahl];
            organisations = new JLabel[anzahl];
            agegroups = new JLabel[anzahl];
            startnumbers = new JLabel[anzahl];
            inputs = new JIntegerField[anzahl];
            if (byTimes) {
                times = new JTimeField[anzahl];
            }
            dl = new SessionedDocumentListener[anzahl];
            fl = new HighPointsListener[anzahl];
            penalties = new JButton[anzahl];
            penaltiestext = new JLabel[anzahl];
            icons = new JIcon[anzahl];

            for (int x = 0; x < anzahl; x++) {
                names[x] = new JLabel();
                organisations[x] = new JLabel();
                agegroups[x] = new JLabel();
                startnumbers[x] = new JLabel();
                dl[x] = new SessionedDocumentListener(
                        new TimeInputListener(new HeatInputConsumer(x), PHeatInputPlugin.this, controller));
                fl[x] = new HighPointsListener(x);
                if (byTimes) {
                    inputs[x] = new JIntegerField(JIntegerField.EMPTY_FIELD, JTimeField.MAX_TIME, false, true);
                    inputs[x].setToolTipText(I18n.getToolTip("TimeInputField"));
                    inputs[x].setValidator((Validator) value -> {
                        value = value / 100;
                        if ((value % 100) >= 60) {
                            return false;
                        }
                        value = value / 100;
                        return value < 1000;
                    });
                } else {
                    inputs[x] = new JIntegerField(JIntegerField.EMPTY_FIELD, Integer.MAX_VALUE, false, true);
                    inputs[x].setToolTipText(I18n.getToolTip("RankInputField"));
                }
                inputs[x].addKeyListener(nextHeatListener);
                inputs[x].getDocument().addDocumentListener(dl[x]);
                inputs[x].addFocusListener(fl[x]);
                inputs[x].setAutoSelectAll(true);
                inputs[x].setHorizontalAlignment(SwingConstants.RIGHT);
                if (byTimes) {
                    times[x] = new JTimeField(inputs[x]);
                }
                penaltiestext[x] = new JLabel();
                penalties[x] = new JButton(I18n.get("Penalty"));
                penalties[x].setToolTipText(I18n.getToolTip("PenaltyButton"));
                penalties[x].addActionListener(new PenaltyListener(x));

                icons[x] = new JIcon(IconManager.getSmallIcon("warn").getImage());
                icons[x].setVisible(false);

                heatPanel.add(new JLabel("" + (x + 1)), CC.xy(2, 4 + 2 * x, "center,center"));
                heatPanel.add(names[x], CC.xy(4, 4 + 2 * x));
                heatPanel.add(organisations[x], CC.xy(6, 4 + 2 * x));
                heatPanel.add(agegroups[x], CC.xy(8, 4 + 2 * x, "center,center"));
                heatPanel.add(icons[x], CC.xy(10, 4 + 2 * x, "center,center"));
                heatPanel.add(startnumbers[x], CC.xy(12, 4 + 2 * x, "center,center"));
                heatPanel.add(inputs[x], CC.xy(14, 4 + 2 * x));
                if (byTimes) {
                    heatPanel.add(times[x], CC.xy(16, 4 + 2 * x));
                }
                heatPanel.add(penaltiestext[x], CC.xy(18, 4 + 2 * x));
                heatPanel.add(penalties[x], CC.xy(20, 4 + 2 * x));
                heatPanel.add(new JLabel("" + (x + 1)), CC.xy(22, 4 + 2 * x, "center,center"));
            }
        }

        @Override
        public void zeigeLaeufe(List<String> namen, int gewaehlt) {
            heat.removeAllItems();
            heat.setModel(new DefaultComboBoxModel<>(namen.toArray(String[]::new)));
            if (gewaehlt >= 0) {
                heat.setSelectedIndex(gewaehlt);
            }
        }

        @Override
        public void zeigeLauf(String disziplin, String altersklasse) {
            discipline.setText(disziplin);
            agegroup.setText(altersklasse);
        }

        @Override
        public void zeigeBlaettern(boolean zurueck, boolean weiter) {
            previous.setEnabled(zurueck);
            next.setEnabled(weiter);
        }

        @Override
        public void zeigeBahn(int bahn, BahnEntry inhalt) {
            inputs[bahn].setEnabled(inhalt.aktiv());
            penalties[bahn].setEnabled(inhalt.aktiv());
            if (inhalt.zeit() == 0) {
                clearInput(bahn);
            } else {
                setTime(bahn, inhalt.zeit());
            }
            names[bahn].setText(inhalt.name());
            organisations[bahn].setText(inhalt.gliederung());
            agegroups[bahn].setText(inhalt.altersklasse());
            startnumbers[bahn].setText(inhalt.startnummer());
            penaltiestext[bahn].setText(inhalt.strafe());
            if (inhalt.zeitlimit() != null) {
                icons[bahn].setVisible(inhalt.zeitlimit());
            }
        }

        @Override
        public void zeigeStrafe(int bahn, String strafe) {
            penaltiestext[bahn].setText(strafe);
        }

        @Override
        public void zeigeZeitlimit(int bahn, boolean ueberschritten) {
            icons[bahn].setVisible(ueberschritten);
        }

        @Override
        public void zeigeAktionen(boolean zieleinlaufMoeglich, boolean zielrichterentscheidMoeglich) {
            zieleinlauf.setEnabled(zieleinlaufMoeglich);
            zielrichterentscheid.setEnabled(zielrichterentscheidMoeglich);
        }

        @Override
        public boolean bestaetigeZeit(ASchwimmer s, int zeit) {
            return TimeWarnings.confirmTime(controller.getWindow(), s, zeit);
        }

        @Override
        public void markiereZeit(int bahn) {
            EDTUtils.requestFocus(controller.getWindow(), inputs[bahn]);
        }

        @Override
        public void fokussiere(int bahn) {
            if (bahn >= 0 && bahn < inputs.length) {
                EDTUtils.waitOnEDT();
                EDTUtils.executeOnEDTAsync(() -> EDTUtils.requestFocus(controller.getWindow(), inputs[bahn]));
            }
        }

        @Override
        public void meldeFehlendeZeiten() {
            Toolkit.getDefaultToolkit().beep();
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        @Override
        public void oeffneZieleinlauf(Lauf<?> lauf) {
            new JZieleinlaufDialog(controller.getWindow(), (Lauf) lauf, PHeatInputPlugin.this::nachZieleinlauf)
                    .setVisible(true);
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        @Override
        public void oeffneZieleinlauf(OWLauf<?> lauf) {
            new JZieleinlaufDialog(controller.getWindow(), (OWLauf) lauf, PHeatInputPlugin.this::nachZieleinlauf)
                    .setVisible(true);
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private AWettkampf wettkampf() {
            return core.getWettkampf();
        }

        @SuppressWarnings("unchecked")
        @Override
        public void oeffneStrafen(ASchwimmer s, int disziplin) {
            editor.runPenaltyEditor(wettkampf(), s, disziplin);
        }

        @SuppressWarnings("unchecked")
        @Override
        public void oeffneStrafen(ASchwimmer s, String runde) {
            editor.runPenaltyEditor(wettkampf(), s, runde);
        }

        @SuppressWarnings("unchecked")
        @Override
        public void oeffneStrafpunkte(ASchwimmer s, int disziplin) {
            editor.runPenaltyPoints(wettkampf(), s, disziplin);
        }

        @SuppressWarnings("unchecked")
        @Override
        public void oeffneStrafpunkte(ASchwimmer s, String runde) {
            editor.runPenaltyPoints(wettkampf(), s, runde);
        }

        @SuppressWarnings("unchecked")
        @Override
        public void oeffneStrafcode(ASchwimmer s, int disziplin) {
            editor.runPenaltyCode(wettkampf(), s, disziplin, core.getWettkampf().getStrafen());
        }

        @SuppressWarnings("unchecked")
        @Override
        public void oeffneStrafcode(ASchwimmer s, String runde) {
            editor.runPenaltyCode(wettkampf(), s, runde, core.getWettkampf().getStrafen());
        }

        @Override
        public void oeffneMittelzeit(ASchwimmer s, int disziplin, int bahn) {
            editor.runMeanTimeEditor(s, disziplin, finishedSuccessfully -> {
                if (finishedSuccessfully && !hasNextLane(bahn, false)) {
                    zeigeZieleinlauf();
                }
            });
        }
    }

    private void nachZieleinlauf(boolean weiter) {
        if (weiter) {
            nextHeat();
        }
    }

    private class PenaltyListener implements java.awt.event.ActionListener {

        private final int index;

        PenaltyListener(int x) {
            index = x;
        }

        @Override
        public void actionPerformed(java.awt.event.ActionEvent arg0) {
            presenter.oeffneStrafen(index);
        }
    }

    private final class HighPointsListener extends FocusAdapter {

        private final int index;

        private String data = "";

        public HighPointsListener(int x) {
            index = x;
        }

        @Override
        public synchronized void focusLost(FocusEvent e) {
            checkTime();
        }

        public boolean checkTime() {
            String data2 = data;
            if (index >= inputs.length) {
                return true;
            }
            data = inputs[index].getText();
            if (data2.equals(data)) {
                return true;
            }
            return presenter.bestaetigeZeit(index);
        }
    }

    private class HeatInputConsumer implements TimeInputAdapter {
        private final int index;

        HeatInputConsumer(int index) {
            this.index = index;
        }

        @Override
        public void updateTime() {
            presenter.zeitGeaendert(index);
            presenter.strafeGeaendert(index);
        }

        @Override
        public ASchwimmer getSchwimmer() {
            return presenter.getSchwimmer(index);
        }

        @Override
        public JIntegerField getInputField() {
            return inputs[index];
        }

        @Override
        public boolean checkHighPoints() {
            return presenter.bestaetigeZeit(index);
        }

        @Override
        public int getDiscipline() {
            return presenter.getDisziplin(index);
        }

        @Override
        public void zeigeZieleinlauf() {
            presenter.zeigeZieleinlauf();
        }

        @Override
        public boolean setStrafen(List<Strafe> strafen) {
            return presenter.setStrafen(index, strafen);
        }

        @Override
        public void updatePenalty() {
            presenter.strafeGeaendert(index);
        }

        @Override
        public void addStrafe(Strafe strafe) {
            presenter.addStrafe(index, strafe);
        }

        @Override
        public void runMeanTimeEditor() {
            presenter.oeffneMittelzeit(index);
        }

        @Override
        public boolean isByTimes() {
            return presenter.isNachZeiten();
        }

        @Override
        public void runPenaltyPoints() {
            presenter.oeffneStrafpunkte(index);
        }

        @Override
        public void runPenaltyCode() {
            presenter.oeffneStrafcode(index);
        }

        @SuppressWarnings("rawtypes")
        @Override
        public AWettkampf getCompetition() {
            return core.getWettkampf();
        }
    }

    class HeatActionListener implements java.awt.event.ActionListener {

        @Override
        public void actionPerformed(java.awt.event.ActionEvent arg0) {
            try {
                presenter.laufGewaehlt(heat.getSelectedIndex());
            } catch (NullPointerException npe) {
                log.warn("Problem during HeatActionListener", npe);
            }
        }
    }

    private int getFocusIndex() {
        for (int x = 0; x < inputs.length; x++) {
            if (inputs[x].hasFocus()) {
                return x;
            }
        }
        return 0;
    }

    private class NextHeatListener extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.isControlDown() && !e.isAltDown() && !e.isAltGraphDown() && !e.isShiftDown()) {
                int index = getFocusIndex();
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER, KeyEvent.VK_DOWN:
                        if (fl[index].checkTime()) {
                            nextHeat();
                        }
                        e.consume();
                        break;
                    case KeyEvent.VK_UP:
                        if (fl[index].checkTime()) {
                            previousHeat(true);
                        }
                        e.consume();
                        break;
                    default:
                        break;
                }
            } else if (!e.isControlDown() && !e.isAltDown() && !e.isAltGraphDown() && !e.isShiftDown()) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER:
                        boolean b = nextLane();
                        if (!b) {
                            zeigeZieleinlauf();
                        }
                        e.consume();
                        break;
                    case KeyEvent.VK_PAGE_DOWN:
                        int index = getFocusIndex();
                        if (fl[index].checkTime()) {
                            nextHeat();
                        }
                        e.consume();
                        break;
                    case KeyEvent.VK_PAGE_UP:
                        previousHeat(true);
                        e.consume();
                        break;
                    case KeyEvent.VK_UP:
                        previousLane();
                        e.consume();
                        break;
                    case KeyEvent.VK_DOWN:
                        nextLane(true);
                        e.consume();
                        break;
                    default:
                        // Nothing to do
                }
            }
        }
    }

    void nextHeat() {
        int index = heat.getSelectedIndex() + 1;
        if (index < heat.getItemCount()) {
            heat.setSelectedIndex(index);
            for (JIntegerField input : inputs) {
                if (input.isEnabled()) {
                    EDTUtils.requestFocus(controller.getWindow(), input);
                    break;
                }
            }
            return;
        }

        Toolkit.getDefaultToolkit().beep();
    }

    void previousHeat(boolean top) {
        int index = heat.getSelectedIndex() - 1;
        if (index >= 0) {
            heat.setSelectedIndex(index);
            if (top) {
                for (JIntegerField input : inputs) {
                    if (input.isEnabled()) {
                        EDTUtils.requestFocus(controller.getWindow(), input);
                        break;
                    }
                }
            } else {
                for (int x = inputs.length - 1; x >= 0; x--) {
                    if (inputs[x].isEnabled()) {
                        JIntegerField input = inputs[x];
                        EDTUtils.requestFocus(controller.getWindow(), input);
                        break;
                    }
                }
            }
            return;
        }

        Toolkit.getDefaultToolkit().beep();
    }

    void zeigeZieleinlauf() {
        presenter.zeigeZieleinlauf();
    }
}
