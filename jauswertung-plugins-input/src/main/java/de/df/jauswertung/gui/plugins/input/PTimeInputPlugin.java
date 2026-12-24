package de.df.jauswertung.gui.plugins.input;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_PENALTY;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.gui.plugins.editor.FEditorPlugin;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.UpdateEvents;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.MessagePanel;
import de.df.jauswertung.gui.util.TimeWarnings;
import de.df.jauswertung.i18n.I18n;
import de.df.jutils.gui.JGlassPanel;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.JIntegerField.Validator;
import de.df.jutils.gui.JTimeField;
import de.df.jutils.gui.border.BorderUtils;
import de.df.jutils.gui.layout.FormLayoutUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.ANullPlugin;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.PanelInfo;
import de.df.jutils.plugin.UpdateEvent;
import net.miginfocom.swing.MigLayout;

public class PTimeInputPlugin extends ANullPlugin {

    public class DirectTimeInputAdapter implements TimeInputAdapter {
        private final int index;

        public DirectTimeInputAdapter(int x) {
            this.index = x;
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
        public void updateTime() {
            presenter.zeitGeaendert(index);
        }

        @Override
        public boolean checkHighPoints() {
            return presenter.bestaetigeZeit(index);
        }

        @Override
        public int getDiscipline() {
            return presenter.getDisziplin();
        }

        @Override
        public void zeigeZieleinlauf() {
        }

        @Override
        public boolean setStrafen(List<Strafe> penalties) {
            return presenter.setStrafen(index, penalties);
        }

        @Override
        public void updatePenalty() {
            presenter.strafeGeaendert(index);
        }

        @Override
        public void addStrafe(Strafe penalty) {
            presenter.addStrafe(index, penalty);
        }

        @Override
        public void runMeanTimeEditor() {
            presenter.oeffneMittelzeit(index);
        }

        @Override
        public boolean isByTimes() {
            return true;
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

    private static final String TITLE_INPUT = I18n.get("TimeInput");

    private IPluginManager controller = null;
    private SessionPlugin core = null;
    private FEditorPlugin editor = null;
    private ZeiteingabePresenter presenter = null;

    private JGlassPanel<JPanel> main = null;
    private JPanel inputPanel = null;
    private JScrollPane scroller = null;

    private JComboBox<Integer> discipline;
    private JComboBox<Integer> amount;
    private JButton more;
    private MessagePanel messages = null;
    private FocusListener flx = null;

    private JLabel startnumber;
    private JLabel name;
    private JLabel gliederung;
    private JLabel agegroup;
    private JLabel disciplineLabel;
    private JLabel input;
    private JLabel time;
    private JLabel penalty;

    private JIntegerField[] startnumbers = new JIntegerField[0];
    private JLabel[] names = new JLabel[0];
    private JLabel[] gliederungen = new JLabel[0];
    private JLabel[] agegroups = new JLabel[0];
    private JIntegerField[] inputs = new JIntegerField[0];
    private KeyListener[] kl = new KeyListener[0];
    private SessionedDocumentListener[] dl = new SessionedDocumentListener[0];
    private FocusListener[] fl = new FocusListener[0];
    private JTimeField[] times = new JTimeField[0];
    private JLabel[] penaltiestext = new JLabel[0];
    private JLabel[] disciplines = new JLabel[0];
    private JButton[] penalties = new JButton[0];

    private ActionListener disciplineListener = null;
    private MoreInputListener moreInputListener = null;

    private boolean byTimes = true;

    public PTimeInputPlugin() {
        super();
    }

    private void zeigeZeilen(int length, boolean byTimesNew) {
        byTimes = byTimesNew;

        FormLayout layout;
        if (byTimes) {
            layout = new FormLayout(
                    "4dlu,fill:default,4dlu,fill:default:grow,"
                            + "4dlu,fill:default:grow,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,"
                            + "4dlu,fill:default,4dlu,center:default,4dlu,fill:default,4dlu",
                    FormLayoutUtils.createLayoutString(1 + length));
            layout.setColumnGroups(new int[][]{{12, 14, 18}});
        } else {
            layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,"
                                            + "4dlu,fill:default:grow,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,"
                                            + "0dlu,0dlu,4dlu,center:default,4dlu,fill:default,4dlu",
                                    FormLayoutUtils.createLayoutString(1 + length));
            layout.setColumnGroups(new int[][]{{12, 18}});
        }
        inputPanel.removeAll();
        inputPanel.setLayout(layout);

        inputPanel.add(startnumber, CC.xy(2, 2, "center,center"));
        inputPanel.add(name, CC.xy(4, 2, "center,center"));
        inputPanel.add(gliederung, CC.xy(6, 2, "center,center"));
        inputPanel.add(agegroup, CC.xy(8, 2, "center,center"));
        inputPanel.add(disciplineLabel, CC.xy(10, 2, "center,center"));
        inputPanel.add(input, CC.xy(12, 2, "center,center"));
        if (byTimes) {
            inputPanel.add(time, CC.xy(14, 2, "center,center"));
        }
        inputPanel.add(penalty, CC.xy(16, 2, "center,center"));

        JIntegerField[] startnumbersNew = new JIntegerField[length];
        JLabel[] namesNew = new JLabel[length];
        JLabel[] gliederungenNew = new JLabel[length];
        JLabel[] agegroupsNew = new JLabel[length];
        JLabel[] disciplinesNew = new JLabel[length];
        JIntegerField[] inputsNew = new JIntegerField[length];
        KeyListener[] klNew = new KeyListener[length];
        SessionedDocumentListener[] dlNew = new SessionedDocumentListener[length];
        FocusListener[] flNew = new FocusListener[length];
        JTimeField[] timesNew = new JTimeField[length];
        JLabel[] penaltiesTextNew = new JLabel[length];
        JButton[] penaltiesNew = new JButton[length];

        for (int x = 0; x < length; x++) {
            if (names.length > x) {
                startnumbersNew[x] = startnumbers[x];
                namesNew[x] = names[x];
                gliederungenNew[x] = gliederungen[x];
                agegroupsNew[x] = agegroups[x];
                disciplinesNew[x] = disciplines[x];
                inputsNew[x] = inputs[x];
                klNew[x] = kl[x];
                dlNew[x] = dl[x];
                flNew[x] = fl[x];
                timesNew[x] = times[x];
                penaltiesNew[x] = penalties[x];
                penaltiesTextNew[x] = penaltiestext[x];

                if (byTimes) {
                    inputsNew[x].setValidator((Validator) value -> {
                        value = value / 100;
                        if ((value % 100) >= 60) {
                            return false;
                        }
                        value = value / 100;
                        return value < 1000;
                    });
                    inputsNew[x].setToolTipText(I18n.getToolTip("TimeInputField"));
                } else {
                    inputsNew[x].setValidator((JIntegerField.Validator) null);
                    inputsNew[x].setToolTipText(I18n.getToolTip("RankInputField"));
                }
            } else {
                StartnumberListener sl = new StartnumberListener(x);
                klNew[x] = new TimeListener(x);
                dlNew[x] = new SessionedDocumentListener(
                        new TimeInputListener(new DirectTimeInputAdapter(x), this, controller));
                flNew[x] = new HighPointsListener(x);

                startnumbersNew[x] = new JIntegerField();
                startnumbersNew[x].setToolTipText(I18n.getToolTip("StartnumberInput"));
                startnumbersNew[x].addKeyListener(moreInputListener);
                startnumbersNew[x].addKeyListener(sl);
                startnumbersNew[x].getDocument().addDocumentListener(sl);
                startnumbersNew[x].setAutoSelectAll(true);
                startnumbersNew[x].setHorizontalAlignment(SwingConstants.RIGHT);
                namesNew[x] = new JLabel();
                gliederungenNew[x] = new JLabel();
                agegroupsNew[x] = new JLabel();
                disciplinesNew[x] = new JLabel();
                inputsNew[x] = new JIntegerField(JIntegerField.EMPTY_FIELD, JTimeField.MAX_TIME, false, true);
                if (byTimes) {
                    inputsNew[x].setValidator((Validator) value -> {
                        value = value / 100;
                        if ((value % 100) >= 60) {
                            return false;
                        }
                        value = value / 100;
                        return value < 1000;
                    });
                    inputsNew[x].setToolTipText(I18n.getToolTip("TimeInputField"));
                }
                inputsNew[x].setAutoSelectAll(true);
                inputsNew[x].setHorizontalAlignment(SwingConstants.RIGHT);
                inputsNew[x].addKeyListener(moreInputListener);
                inputsNew[x].getDocument().addDocumentListener(dlNew[x]);
                inputsNew[x].addKeyListener(klNew[x]);
                inputsNew[x].addFocusListener(flNew[x]);
                timesNew[x] = new JTimeField(inputsNew[x]);
                penaltiesTextNew[x] = new JLabel();
                penaltiesNew[x] = new JButton(I18n.get("Penalty"));
                penaltiesNew[x].setToolTipText(I18n.getToolTip("PenaltyButton"));
                penaltiesNew[x].addActionListener(new PenaltyListener(x));
                penaltiesNew[x].addKeyListener(new PenaltyKeyListener(x));

                inputsNew[x].addFocusListener(flx);
                startnumbersNew[x].addFocusListener(flx);
            }
            inputPanel.add(startnumbersNew[x], CC.xy(2, 4 + (2 * x)));
            inputPanel.add(namesNew[x], CC.xy(4, 4 + (2 * x)));
            inputPanel.add(gliederungenNew[x], CC.xy(6, 4 + (2 * x)));
            inputPanel.add(agegroupsNew[x], CC.xy(8, 4 + (2 * x)));
            inputPanel.add(disciplinesNew[x], CC.xy(10, 4 + (2 * x)));
            inputPanel.add(inputsNew[x], CC.xy(12, 4 + (2 * x)));
            if (byTimes) {
                inputPanel.add(timesNew[x], CC.xy(14, 4 + (2 * x)));
            }
            inputPanel.add(penaltiesTextNew[x], CC.xy(16, 4 + (2 * x)));
            inputPanel.add(penaltiesNew[x], CC.xy(18, 4 + (2 * x)));
        }

        startnumbers = startnumbersNew;
        names = namesNew;
        gliederungen = gliederungenNew;
        agegroups = agegroupsNew;
        disciplines = disciplinesNew;
        inputs = inputsNew;
        kl = klNew;
        dl = dlNew;
        fl = flNew;
        times = timesNew;
        penaltiestext = penaltiesTextNew;
        penalties = penaltiesNew;
    }

    private void initVariables() {
        disciplineListener = new DisciplineListener();
        moreInputListener = new MoreInputListener();

        startnumber = new JLabel(I18n.get("Startnumber"));
        name = new JLabel(I18n.get("Name"));
        gliederung = new JLabel(I18n.get("Organisation"));
        agegroup = new JLabel(I18n.get("AgeGroup"));
        disciplineLabel = new JLabel(I18n.get("Discipline"));
        input = new JLabel(TITLE_INPUT);
        time = new JLabel(I18n.get("Time"));
        penalty = new JLabel(I18n.get("Penalty"));

        discipline = new JComboBox<>();
        discipline.setToolTipText(I18n.getToolTip("SelectNumberOfDiscipline"));
        amount = new JComboBox<>(new Integer[]{5, 10, 15, 20, 25, 30, 40, 50});
        amount.addActionListener(new AmountActionListener());
        amount.setToolTipText(I18n.getToolTip("NumberOfInputLines"));
        more = new JButton(I18n.get("More"));
        more.setToolTipText(I18n.getToolTip("PrepareForNewInput"));
        more.addActionListener(e -> {
            prepareMoreInput();
        });

        flx = new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                int miny = 0;
                int height = 0;
                if (startnumbers.length > 1) {
                    miny = startnumbers[0].getY();
                    height = startnumbers[1].getY() - miny;
                }

                Rectangle r = new Rectangle();
                scroller.computeVisibleRect(r);

                JScrollBar bar = scroller.getVerticalScrollBar();
                int min = bar.getValue();
                int max = min + r.height;

                Component c = e.getComponent();
                if (c.getY() - height + 1 < min) {
                    int pos = c.getY() - height + 1;
                    if (pos <= miny) {
                        pos = 0;
                    }
                    bar.setValue(pos);
                } else if (c.getY() + 2 * c.getHeight() > max) {
                    int diff = c.getY() + 2 * c.getHeight() - max;
                    bar.setValue(min + diff);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                // Nothing to do
            }
        };
    }

    void prepareMoreInput() {
        if (more.isEnabled()) {
            for (int x = 0; x < names.length; x++) {
                startnumbers[x].setText("");
            }
        }
        EDTUtils.requestFocus(startnumbers[0]);
    }

    private final class HighPointsListener extends FocusAdapter {

        private int index = 0;

        private String data = "";

        public HighPointsListener(int x) {
            index = x;
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (presenter.getSchwimmer(index) == null) {
                return;
            }
            if (inputs[index].getText().equals(data)) {
                return;
            }
            data = inputs[index].getText();
            presenter.bestaetigeZeit(index);
        }
    }

    class ScrollableJPanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 0;
            // return getScrollableUnitIncrement(visibleRect, orientation,
            // direction);
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            if (orientation == SwingConstants.HORIZONTAL) {
                return 0;
            }
            if ((names == null) || (names.length <= 1)) {
                return 0;
            }

            Component[] cs = getComponents();
            Component c = null;
            for (Component c1 : cs) {
                if (c1.hasFocus()) {
                    c = c1;
                    break;
                }
            }

            JLabel a = names[0];
            JLabel b = names[1];
            int diff = b.getY() - a.getY();
            // int space = diff - a.getHeight();

            if (c == null) {
                // No Component has focus, so we use default size;
                return diff;
            }
            if (direction > 0) {
                if (!visibleRect.contains(c.getX(), c.getY()) || !visibleRect.contains(c.getX(), c.getY() + 2 * diff)) {
                    return diff;
                }
            } else {
                if (!visibleRect.contains(c.getX(), c.getY() - diff)
                        || !visibleRect.contains(c.getX(), c.getY() + diff)) {
                    return diff;
                }
            }
            return 0;
        }

    }

    void initPanel() {
        initVariables();
        inputPanel = new ScrollableJPanel();

        scroller = new JScrollPane(inputPanel, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                                   ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.getVerticalScrollBar().setUnitIncrement(30);
        scroller.getHorizontalScrollBar().setUnitIncrement(30);
        scroller.setBorder(null);

        JPanel in = new JPanel();
        in.setBorder(BorderUtils.createLabeledBorder(TITLE_INPUT));
        // in.setLayout(new BorderLayout(0, 0));
        // in.add(scroller);
        in.setLayout(new FormLayout("0dlu,fill:default:grow,0dlu", "0dlu,fill:default,0dlu"));
        in.add(scroller, CC.xy(2, 2));

        FormLayout layout = new FormLayout("4dlu,fill:default:grow,4dlu,fill:default:grow,4dlu",
                                           "4dlu,fill:default,4dlu,fill:default:grow,4dlu");
        layout.setColumnGroups(new int[][]{{2, 4}});
        JPanel innerPanel = new JPanel(layout);
        innerPanel.add(createTopLeftPanel(), CC.xy(2, 2));
        innerPanel.add(createTopRightPanel(), CC.xy(4, 2));
        innerPanel.add(in, CC.xyw(2, 4, 3));

        JPanel panel = new JPanel(new MigLayout("", "[fill, grow, ::1200lp]", "[fill]"));
        panel.add(innerPanel);

        JPanel infopanel = new JPanel();
        infopanel.setName("Info");
        infopanel.setBorder(BorderUtils.createLabeledBorder(I18n.get("Information")));
        infopanel.add(new JLabel(I18n.get("TimeInputInfo")));

        main = new JGlassPanel<>(panel);
        main.setName(TITLE_INPUT);
        main.setEnabled(false);

        JPanel glass = main.getGlassPanel();
        layout = new FormLayout("4dlu:grow,fill:default,4dlu:grow", "4dlu:grow,fill:default,4dlu:grow");
        layout.setRowGroups(new int[][]{{1, 3}});
        layout.setColumnGroups(new int[][]{{1, 3}});
        glass.setLayout(layout);
        glass.add(infopanel, CC.xy(2, 2));
    }

    private JPanel createTopLeftPanel() {
        FormLayout layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,4dlu",
                                           "4dlu,fill:default,4dlu,fill:default," + "4dlu,fill:default,4dlu");
        layout.setRowGroups(new int[][]{{2, 4}});
        JPanel top = new JPanel(layout);
        top.setBorder(BorderUtils.createLabeledBorder(I18n.get("Selection")));

        top.add(new JLabel(I18n.get("Discipline")), CC.xy(2, 2));
        top.add(new JLabel(I18n.get("Amount")), CC.xy(2, 4));

        top.add(discipline, CC.xy(4, 2));
        top.add(amount, CC.xy(4, 4));
        top.add(more, CC.xy(4, 6, "right,center"));

        return top;
    }

    private JPanel createTopRightPanel() {
        messages = new MessagePanel(I18n.get("ErrorsOccured"), I18n.get("Ok"),
                                    new String[]{I18n.get("TimesIncorrect"), I18n.get("StartnumbersIncorrect"),
                                            I18n.get("SwimmerHasLessDisciplines"), I18n.get("DoesNotParticipate")});
        messages.setBorder(BorderUtils.createLabeledBorder(I18n.get("Status")));
        return messages;
    }

    @Override
    public PanelInfo[] getPanelInfos() {
        return new PanelInfo[]{new PanelInfo(TITLE_INPUT, IconManager.getBigIcon("timeinput"), true, false, 340) {

            @Override
            public JPanel getPanelI() {
                if (main == null) {
                    initPanel();
                    presenter.aendereZeilen();
                    dataUpdated(UpdateEvents.EVERYTHING_CHANGED);
                }
                return main;
            }
        }};
    }

    @Override
    public void setController(IPluginManager controller, String uid) {
        this.controller = controller;
        core = (SessionPlugin) controller.getFeature("de.df.jauswertung.core", uid);
        editor = (FEditorPlugin) controller.getFeature("de.df.jauswertung.editor", uid);
        presenter = new ZeiteingabePresenter(core::getWettkampf, core.createZeiteingabeService(this),
                (s, disziplin) -> controller.sendDataUpdateEvent("SetPenalty", REASON_POINTS_CHANGED | REASON_PENALTY, s,
                                                                 disziplin, this));
        presenter.setView(new ZeiteingabePanel());
    }

    @Override
    public synchronized void dataUpdated(UpdateEvent due) {
        if (main == null) {
            return;
        }
        if (due.isSource(this)) {
            return;
        }
        presenter.aktualisiere();
    }

    private int currentRow() {
        for (int x = 0; x < inputs.length; x++) {
            if (inputs[x].hasFocus() || startnumbers[x].hasFocus() || penalties[x].hasFocus()) {
                return x;
            }
        }
        return 0;
    }

    void nextRow() {
        nextRow(currentRow());
    }

    void nextRow(int index) {
        index++;
        if (index < inputs.length) {
            EDTUtils.requestFocus(startnumbers[index]);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    void previousRow(int index) {
        index--;
        if (index >= 0) {
            EDTUtils.requestFocus(startnumbers[index]);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void setInput(int x, String value) {
        if (!value.equals(inputs[x].getText())) {
            inputs[x].getDocument().removeDocumentListener(dl[x]);
            inputs[x].setText(value);
            dl[x].updateWith(value);
            inputs[x].getDocument().addDocumentListener(dl[x]);
        }
    }

    private void setTime(int x, int value) {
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

    private final class ZeiteingabePanel implements ZeiteingabeView {

        @Override
        public int getZeilenanzahl() {
            return amount.getSelectedIndex() > -1 ? (Integer) amount.getSelectedItem() : 0;
        }

        @Override
        public String getStartnummerText(int zeile) {
            return startnumbers[zeile].getText();
        }

        @Override
        public boolean isStartnummerGueltig(int zeile) {
            return startnumbers[zeile].isValidInt();
        }

        @Override
        public int getStartnummer(int zeile) {
            return startnumbers[zeile].getInt();
        }

        @Override
        public boolean isZeitGueltig(int zeile) {
            return byTimes ? times[zeile].isValidValue() : inputs[zeile].isValidInt();
        }

        @Override
        public int getZeit(int zeile) {
            return byTimes ? times[zeile].getTimeAsInt() : inputs[zeile].getInt();
        }

        @Override
        public void setAktiv(boolean aktiv) {
            main.setEnabled(aktiv);
        }

        @Override
        public void zeigeDisziplinen(int anzahl, int gewaehlt) {
            discipline.removeActionListener(disciplineListener);
            discipline.removeAllItems();
            for (int x = 1; x <= anzahl; x++) {
                discipline.addItem(x);
            }
            discipline.setSelectedIndex(gewaehlt);
            discipline.addActionListener(disciplineListener);
        }

        @Override
        public void zeigeZeilen(int anzahl, boolean nachZeiten) {
            PTimeInputPlugin.this.zeigeZeilen(anzahl, nachZeiten);
        }

        @Override
        public void zeigeZeile(int zeile, ZeiteingabeEntry inhalt, boolean mitEingabe) {
            names[zeile].setForeground(inhalt.doppelt() ? Color.RED : penaltiestext[zeile].getForeground());
            names[zeile].setText(inhalt.name());
            gliederungen[zeile].setText(inhalt.gliederung());
            agegroups[zeile].setText(inhalt.altersklasse());
            disciplines[zeile].setText(inhalt.disziplin());
            if (mitEingabe) {
                if (inhalt.zeit() > 0) {
                    setTime(zeile, inhalt.zeit());
                } else {
                    setInput(zeile, "");
                }
            }
            inputs[zeile].setEnabled(inhalt.eingabeAktiv());
            if (inhalt.strafe() != null) {
                penaltiestext[zeile].setText(inhalt.strafe());
                penalties[zeile].setEnabled(inhalt.strafeAktiv());
            }
        }

        @Override
        public void zeigeStatus(ZeiteingabeStatus status) {
            zeige(0, status.zeiten());
            zeige(1, status.startnummern());
            zeige(2, status.disziplinen());
            zeige(3, status.teilnahme());
            more.setEnabled(status.fehlerfrei());
        }

        private void zeige(int meldung, boolean sichtbar) {
            if (sichtbar) {
                messages.showMessage(meldung);
            } else {
                messages.hideMessage(meldung);
            }
        }

        @Override
        public boolean bestaetigeZeit(ASchwimmer s, int zeit) {
            return TimeWarnings.confirmTime(controller.getWindow(), s, zeit);
        }

        @Override
        public void markiereZeit(int zeile) {
            EDTUtils.requestFocus(inputs[zeile]);
        }

        @Override
        public void oeffneStrafen(ASchwimmer s, int disziplin) {
            editor.runPenaltyEditor(core.getWettkampf(), s, disziplin);
        }

        @Override
        public void oeffneStrafpunkte(ASchwimmer s, int disziplin) {
            editor.runPenaltyPoints(core.getWettkampf(), s, disziplin);
        }

        @Override
        public void oeffneStrafcode(ASchwimmer s, int disziplin) {
            editor.runPenaltyCode(core.getWettkampf(), s, disziplin, core.getWettkampf().getStrafen());
        }

        @Override
        public void oeffneMittelzeit(ASchwimmer s, int disziplin) {
            editor.runMeanTimeEditor(s, disziplin);
        }
    }

    final class MoreInputListener extends KeyAdapter {
        @Override
        public void keyReleased(KeyEvent e) {
            if (e.isConsumed()) {
                return;
            }
            if (e.isControlDown() && !e.isAltDown() && !e.isAltGraphDown() && !e.isShiftDown()) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    prepareMoreInput();
                    e.consume();
                    return;
                }
            }
            if (!e.isControlDown() && !e.isAltDown() && !e.isAltGraphDown() && !e.isShiftDown()) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    nextRow();
                    e.consume();
                    return;
                }
            }
        }
    }

    final class AmountActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            presenter.aendereZeilen();
        }
    }

    final class DisciplineListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            presenter.disziplinGewaehlt(discipline.getSelectedIndex());
        }
    }

    final class TimeListener extends KeyAdapter {

        final int index;

        public TimeListener(int index) {
            this.index = index;
        }

        @Override
        public void keyReleased(KeyEvent e) {
            if (e.isConsumed()) {
                return;
            }
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    if (index > 0) {
                        EDTUtils.requestFocus(inputs[index - 1]);
                    }
                    e.consume();
                    break;
                case KeyEvent.VK_DOWN:
                    if (index + 1 < inputs.length) {
                        EDTUtils.requestFocus(inputs[index + 1]);
                    }
                    e.consume();
                    break;
                case KeyEvent.VK_LEFT:
                    if (e.isControlDown()) {
                        EDTUtils.requestFocus(startnumbers[index]);
                        e.consume();
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (e.isControlDown()) {
                        EDTUtils.requestFocus(penalties[index]);
                        e.consume();
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private final class StartnumberListener implements DocumentListener, KeyListener {

        final int index;

        public StartnumberListener(int index) {
            this.index = index;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            presenter.startnummerGeaendert(index);
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            insertUpdate(e);
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            insertUpdate(e);
        }

        @Override
        public void keyPressed(KeyEvent e) {
        }

        @Override
        public void keyTyped(KeyEvent e) {
        }

        @Override
        public void keyReleased(KeyEvent e) {
            if (e.isConsumed()) {
                return;
            }
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    if (index > 0) {
                        EDTUtils.requestFocus(startnumbers[index - 1]);
                    }
                    e.consume();
                    break;
                case KeyEvent.VK_DOWN:
                    if (index + 1 < startnumbers.length) {
                        EDTUtils.requestFocus(startnumbers[index + 1]);
                    }
                    e.consume();
                    break;
                case KeyEvent.VK_RIGHT:
                    if (e.isControlDown()) {
                        EDTUtils.requestFocus(inputs[index]);
                        e.consume();
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private final class PenaltyKeyListener extends KeyAdapter {

        final int index;

        public PenaltyKeyListener(int index) {
            this.index = index;
        }

        private void setNoPenalty() {
            presenter.entferneStrafen(index);
        }

        @Override
        public void keyReleased(KeyEvent evt) {
            char key = evt.getKeyChar();
            if (key == '+') {
                nextRow(index);
            } else if (key == '-') {
                previousRow(index);
            } else if (key == '#') {
                setNoPenalty();
            }
        }
    }

    private class PenaltyListener implements ActionListener {

        private int index = 0;

        public PenaltyListener(int x) {
            index = x;
        }

        @Override
        public void actionPerformed(ActionEvent arg0) {
            presenter.oeffneStrafen(index);
        }
    }
}
