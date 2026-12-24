package de.df.jauswertung.gui.plugins.check;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.plugins.editor.FEditorPlugin;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.TimeWarnings;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.valueobjects.TimeStatus;
import de.df.jutils.gui.JGlassPanel;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.JIntegerField.Validator;
import de.df.jutils.gui.JTimeField;
import de.df.jutils.gui.JTransparentButton;
import de.df.jutils.gui.border.BorderUtils;
import de.df.jutils.gui.layout.CenterLayout;
import de.df.jutils.gui.layout.FormLayoutUtils;
import de.df.jutils.gui.util.EDTUtils;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.List;

public class ZeitenPrueflistePanel extends JGlassPanel<JPanel> implements ZeitenPrueflisteView {

    private final SessionPlugin core;
    private final FEditorPlugin editor;
    private final JMissingInputFrame parent;

    private final ZeitenPrueflistePresenter presenter;

    private JIntegerField[][] input = new JIntegerField[0][0];
    private JLabel[][] penaltytext = new JLabel[0][0];

    private JList<String> disciplines;
    private JPanel container;
    private CardLayout layout;

    private final JPanel panel;

    ZeitenPrueflistePanel(JMissingInputFrame parent, SessionPlugin core, FEditorPlugin editor, ZeitartStrategy art) {
        super(new JPanel());
        panel = getComponent();
        panel.setBorder(BorderUtils.createSpaceBorder());
        this.core = core;
        this.editor = editor;
        this.parent = parent;
        this.presenter = new ZeitenPrueflistePresenter(art, core::getWettkampf, s -> {
            parent.check(s);
            parent.updateGUI();
        });
        presenter.setView(this);

        init();
    }

    public boolean hasChanged() {
        return presenter.hasChanged();
    }

    public void unsetChanged() {
        presenter.unsetChanged();
    }

    private void init() {
        JLabel info = new JLabel(I18n.get("NoMissingTimesInfo"));
        info.setBorder(BorderUtils.createLabeledBorder(I18n.get("Information"), true));
        getGlassPanel().setLayout(new CenterLayout());
        getGlassPanel().add(info);

        setEnabled(false);

        layout = new CardLayout();
        container = new JPanel(layout);

        disciplines = new JList<>();
        disciplines.setVisibleRowCount(5);
        disciplines.setFixedCellWidth(100);
        disciplines.setCellRenderer(new DisciplineListRenderer());
        disciplines.addListSelectionListener(e -> {
            layout.show(container, "" + disciplines.getSelectedIndex());
        });
        JScrollPane scr1 = new JScrollPane(disciplines);
        scr1.setBorder(BorderUtils.createLabeledBorder(I18n.get("Disciplines")));

        panel.setLayout(new BorderLayout(5, 5));
        panel.add(scr1, BorderLayout.WEST);
        panel.add(container, BorderLayout.CENTER);
    }

    void updateData() {
        presenter.aktualisiereDaten();
    }

    void check(ASchwimmer s) {
        presenter.pruefe(s);
    }

    void updateGUI() {
        presenter.zeige();
    }

    public void updatePenalties() {
        presenter.zeigeStrafen();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void zeige(int dcount, List<List<ZeitenPrueflisteEntry>> zeilen, boolean mitStrafen) {
        setEnabled(!zeilen.isEmpty());
        container.removeAll();
        if (zeilen.isEmpty()) {
            return;
        }

        JGlassPanel<JPanel>[] panels = new JGlassPanel[dcount];
        input = new JIntegerField[dcount][0];
        penaltytext = new JLabel[dcount][0];

        LinkedList<String> discs = new LinkedList<>();
        for (int x = 0; x < dcount; x++) {
            discs.addLast(I18n.get("DisciplineNumber", x + 1));
            panels[x] = new JGlassPanel<>(new JPanel());
            JScrollPane scroller = new JScrollPane(panels[x]);
            scroller.setBorder(BorderUtils.createLabeledBorder(I18n.get("DisciplineNumber", x + 1)));
            scroller.getHorizontalScrollBar().setUnitIncrement(10);
            scroller.getVerticalScrollBar().setUnitIncrement(10);
            container.add(scroller, "" + x);
        }

        for (int x = 0; x < zeilen.size(); x++) {
            List<ZeitenPrueflisteEntry> disziplin = zeilen.get(x);
            input[x] = new JIntegerField[disziplin.size()];
            penaltytext[x] = new JLabel[disziplin.size()];

            JPanel p = panels[x].getComponent();
            FormLayout formlayout = new FormLayout(
                    "4dlu,right:default,4dlu,fill:default:grow," + "4dlu,fill:default:grow,4dlu,fill:default:grow,"
                            + "4dlu,fill:default:grow,4dlu,fill:default,"
                            + "4dlu,fill:default:grow,4dlu,fill:default:grow,"
                            + (mitStrafen ? "4dlu,fill:default:grow,4dlu,fill:default," : "")
                            + "4dlu,fill:default,4dlu,fill:default,4dlu",
                    FormLayoutUtils.createLayoutString(disziplin.size() + 1));
            int editSpalte = mitStrafen ? 22 : 18;
            p.setLayout(formlayout);
            p.add(new JLabel(I18n.get("StartnumberShort")), CC.xy(2, 2, "center,center"));
            p.add(new JLabel(I18n.get("Name")), CC.xy(4, 2, "center,center"));
            p.add(new JLabel(I18n.get("Organisation")), CC.xy(6, 2, "center,center"));
            p.add(new JLabel(I18n.get("AgeGroup")), CC.xy(8, 2, "center,center"));
            p.add(new JLabel(I18n.get("Discipline")), CC.xy(10, 2, "center,center"));
            p.add(new JLabel(I18n.get("TimeInput")), CC.xy(14, 2, "center,center"));
            p.add(new JLabel(I18n.get("Time")), CC.xy(16, 2, "center,center"));
            if (mitStrafen) {
                p.add(new JLabel(I18n.get("Penalty")), CC.xy(18, 2, "center,center"));
            }
            p.add(new JLabel(I18n.get("Rec-Value")), CC.xy(editSpalte + 2, 2, "center,center"));
            for (int y = 0; y < disziplin.size(); y++) {
                ZeitenPrueflisteEntry zeile = disziplin.get(y);
                input[x][y] = new JIntegerField(JTimeField.MAX_TIME, false, true);
                input[x][y].setValidator((Validator) value -> {
                    value = value / 100;
                    if ((value % 100) >= 60) {
                        return false;
                    }
                    value = value / 100;
                    return value < 1000;
                });
                input[x][y].addKeyListener(new CursorListener(x, y));
                input[x][y].setHorizontalAlignment(SwingConstants.RIGHT);
                input[x][y].setAutoSelectAll(true);
                JTimeField time = new JTimeField(input[x][y]);
                JButton penalty = new JButton(I18n.get("Penalty"));
                penaltytext[x][y] = new JLabel(zeile.strafe());
                JButton edit = new JTransparentButton(IconManager.getSmallIcon("edit"));
                JLabel signal = new JLabel();

                if (zeile.bearbeitbar()) {
                    if (zeile.zeit() > 0) {
                        time.setTimeAsInt(zeile.zeit());
                    }
                    updateStatus(signal, zeile.status());
                    input[x][y].addFocusListener(new HighPointsListener(x, y));
                    input[x][y].getDocument().addDocumentListener(new InputListener(x, y, time));
                    int d = x;
                    int i = y;
                    penalty.addActionListener(e -> presenter.vergebeStrafe(d, i));
                    edit.addActionListener(e -> presenter.bearbeite(d, i));
                } else {
                    time.setEnabled(false);
                    penalty.setEnabled(false);
                    penaltytext[x][y].setEnabled(false);
                    edit.setEnabled(false);
                }

                p.add(new JLabel(zeile.startnummer()), CC.xy(2, y * 2 + 4));
                p.add(new JLabel(zeile.name()), CC.xy(4, y * 2 + 4));
                p.add(new JLabel(zeile.gliederung()), CC.xy(6, y * 2 + 4));
                p.add(new JLabel(zeile.altersklasse()), CC.xy(8, y * 2 + 4));
                p.add(new JLabel(zeile.disziplin()), CC.xy(10, y * 2 + 4));
                p.add(signal, CC.xy(12, y * 2 + 4));
                p.add(input[x][y], CC.xy(14, y * 2 + 4));
                p.add(time, CC.xy(16, y * 2 + 4));
                if (mitStrafen) {
                    p.add(penaltytext[x][y], CC.xy(18, y * 2 + 4));
                    p.add(penalty, CC.xy(20, y * 2 + 4));
                }
                p.add(edit, CC.xy(editSpalte, y * 2 + 4));
                p.add(new JLabel(zeile.rekord()), CC.xy(editSpalte + 2, y * 2 + 4, "right,fill"));
            }
        }

        int index = Math.max(0, disciplines.getSelectedIndex());
        disciplines.setListData(discs.toArray(new String[0]));
        if (index < discs.size()) {
            disciplines.setSelectedIndex(index);
        } else {
            disciplines.setSelectedIndex(0);
        }
    }

    static void updateStatus(JLabel label, TimeStatus ts) {
        switch (ts) {
            case FAST:
                label.setIcon(IconManager.getSmallIcon("fast"));
                label.setToolTipText(I18n.getToolTip("TimeTooLow"));
                break;
            case SLOW:
                label.setIcon(IconManager.getSmallIcon("slow"));
                label.setToolTipText(I18n.getToolTip("TimeTooHigh"));
                break;
            default:
                break;
        }
    }

    @Override
    public void zeigeStrafe(int disziplin, int index, String strafe) {
        penaltytext[disziplin][index].setText(strafe);
    }

    @Override
    public boolean bestaetigeZeit(ASchwimmer s, int zeit) {
        return TimeWarnings.confirmTime(SwingUtilities.getWindowAncestor(this), s, zeit);
    }

    @Override
    public void markiereZeit(int disziplin, int index) {
        EDTUtils.requestFocus(input[disziplin][index]);
    }

    @Override
    public void bearbeite(ASchwimmer s) {
        editor.editSchwimmer(parent, s, false);
    }

    @Override
    public void vergebeStrafe(ASchwimmer s, int disziplin) {
        editor.runPenaltyEditor(parent, core.getWettkampf(), s, disziplin);
    }

    private class InputListener implements DocumentListener {

        private final int x;
        private final int y;
        private final JTimeField time;

        InputListener(int x, int y, JTimeField time) {
            this.x = x;
            this.y = y;
            this.time = time;
        }

        @Override
        public void insertUpdate(DocumentEvent arg0) {
            changedUpdate(arg0);
        }

        @Override
        public void removeUpdate(DocumentEvent arg0) {
            changedUpdate(arg0);
        }

        @Override
        public void changedUpdate(DocumentEvent arg0) {
            presenter.zeitEingegeben(x, y, time.getTimeAsInt());
        }
    }

    /** Reports a time when its field is left after its text has changed. */
    private final class HighPointsListener extends FocusAdapter {

        private final int index;
        private final int disz;

        private String data = "";

        HighPointsListener(int x, int y) {
            this.disz = x;
            this.index = y;
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (input[disz][index].getText().equals(data)) {
                return;
            }
            data = input[disz][index].getText();
            presenter.zeitVerlassen(disz, index);
        }
    }

    private class CursorListener implements KeyListener {

        private final int index;
        private final int disziplin;

        public CursorListener(int d, int index) {
            this.index = index;
            this.disziplin = d;
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if ((index > 0) && (e.getKeyCode() == KeyEvent.VK_UP)) {
                EDTUtils.requestFocus(input[disziplin][index - 1]);
            }
            if ((index + 1 < input[disziplin].length)
                    && ((e.getKeyCode() == KeyEvent.VK_DOWN) || (e.getKeyCode() == KeyEvent.VK_ENTER))) {
                EDTUtils.requestFocus(input[disziplin][index + 1]);
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            // keyPressed(e);
        }

        @Override
        public void keyTyped(KeyEvent e) {
            keyPressed(e);
        }
    }

}
