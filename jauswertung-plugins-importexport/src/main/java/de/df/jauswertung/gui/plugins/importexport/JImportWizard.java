package de.df.jauswertung.gui.plugins.importexport;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;
import com.xduke.xswing.DataTipManager;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.UpdateEventConstants;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.WizardUIElementsProvider;
import de.df.jauswertung.io.*;
import de.df.jauswertung.io.exception.NotEnabledException;
import de.df.jauswertung.io.exception.NotSupportedException;
import de.df.jauswertung.io.model.TeamMembersImportDto;
import de.df.jauswertung.io.value.ZWStartnummer;
import de.df.jauswertung.util.SearchUtils;
import de.df.jauswertung.util.valueobjects.Teammember;
import de.df.jutils.gui.autocomplete.FileAutoCompleter;
import de.df.jutils.gui.border.ShadowBorder;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.gui.util.UIStateUtils;
import de.df.jutils.gui.wizard.*;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.util.StringTools;
import de.df.jutils.util.SystemOutFeedback;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.OldExcelFormatException;
import org.apache.poi.hssf.record.RecordInputStream.LeftoverDataException;
import org.lisasp.swing.filechooser.platform.FileChooserUtils;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.BooleanSupplier;

import static java.util.Arrays.stream;

@Slf4j
class JImportWizard extends JWizardFrame implements FinishListener, CancelListener {

    private final SessionPlugin core;
    private final IPluginManager controller;

    private final JTypeChooser type;
    private final JFormatChooser format;
    private final JFilePage file;
    private final SelectionPage selection;
    private Object results = null;
    private volatile int currentRunId = 0;

    public JImportWizard(JFrame parent, SessionPlugin c, IPluginManager con, ImportExportMode mode) {
        super(parent, I18n.get("Import"), WizardUIElementsProvider.getInstance(), false);
        if (c == null) {
            throw new NullPointerException("coreplugin must not be null");
        }
        if (parent == null) {
            throw new NullPointerException("Parent window must not be null");
        }
        core = c;
        controller = con;

        JWizard wizard = getWizard();

        wizard.addListener(this);

        type = new JTypeChooser(mode);
        wizard.addPage(type);

        format = new JFormatChooser();
        wizard.addPage(format);

        file = new JFilePage();
        wizard.addPage(file);

        wizard.addPage(new JProgressPage());
        selection = new SelectionPage(() -> core.getMannschaftWettkampf(), () -> results);
        wizard.addPage(selection);

        wizard.addPage(new JImportPage());

        setResizable(true);
        setIconImage(parent.getIconImage());
        pack();
        UIStateUtils.uistatemanage(parent, this, JImportWizard.class.getName());

        addActions();
    }

    private void addActions() {
        KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escapeAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        };
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "ESCAPE");
        getRootPane().getActionMap().put("ESCAPE", escapeAction);
    }

    @Override
    public void setVisible(boolean visible) {
        startNewRun();
        results = null;
        if (visible) {
            getWizard().setFinishButtonEnabled(false);
        }
        super.setVisible(visible);
    }

    /**
     * A reader that was started before belongs to an outdated run, and its result is ignored.
     */
    private int startNewRun() {
        return ++currentRunId;
    }

    private boolean isCurrent(int runId) {
        return runId == currentRunId;
    }

    void browseFile() {
        IImporter i = ImportManager.getImporter(format.getSelectedItemname());
        String[] names = null;
        if (ImportManager.isMultifileImportAllowed(getSelectedImportType())) {
            names = FileChooserUtils.openFiles(JImportWizard.this, new SimpleFileFilter(i.getName(), i.getSuffixes()));
        } else {
            String name = FileChooserUtils.openFile(JImportWizard.this,
                                                    new SimpleFileFilter(i.getName(), i.getSuffixes()));
            if (name != null) {
                names = new String[]{name};
            }
        }
        if (names != null) {
            file.filename.setText(StringTools.concatenateFilenames(names));
        }
        file.update();
    }

    @Override
    public void finish() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        EDTUtils.setEnabled(this, false);

        ImportExportTypes importType = getSelectedImportType();
        Object data = results == null ? null : selection.updateResult(results);

        SwingWorker<Boolean, Object> sw = new SwingWorker<>() {

            @Override
            protected Boolean doInBackground() {
                return finishImport(importType, data);
            }

            @Override
            protected void done() {
                setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                boolean success = false;
                try {
                    success = get();
                    results = null;
                } catch (InterruptedException | ExecutionException e) {
                    log.warn("Problem while finishing import", e);
                }
                if (success) {
                    JImportWizard.this.setEnabled(true);
                    JImportWizard.this.setVisible(false);
                } else {
                    DialogUtils.warn(JImportWizard.this, I18n.get("ImportFailed"), I18n.get("ImportFailed.Note"));
                    JImportWizard.this.setEnabled(true);
                }
            }
        };
        sw.execute();
    }

    @SuppressWarnings({"rawtypes"})
    private boolean finishImport(ImportExportTypes importType, Object importedData) {
        Object data = null;
        if (importedData != null) {
            try (var _ = core.startModelChange()) {
                data = ImportManager.finishImport(importType, core.getWettkampf(), importedData,
                                                  new SystemOutFeedback());
            }
            if (data != null) {
                switch (importType) {
                    case REGISTRATION:
                        controller.sendDataUpdateEvent("Import",
                                                       UpdateEventConstants.REASON_NEW_TN | UpdateEventConstants.REASON_GLIEDERUNG_CHANGED, data,
                                                       null, null);
                        break;
                    case REGISTRATION_UPDATE:
                    case STARTERS, TEAM_MEMBERS:
                        controller.sendDataUpdateEvent("Import",
                                                       UpdateEventConstants.REASON_SWIMMER_CHANGED, data,
                                                       null, null);
                        break;
                    case HEAT_LIST:
                        core.setWettkampf((AWettkampf) data, false, "Import");
                        controller.sendDataUpdateEvent("Import", UpdateEventConstants.REASON_LAUF_LIST_CHANGED, data, null,
                                                       null);
                        break;
                    case HEAT_TIMES:
                    case RESULTS:
                        core.setWettkampf((AWettkampf) data, false, "Import");
                        controller.sendDataUpdateEvent("Import",
                                                       UpdateEventConstants.REASON_POINTS_CHANGED | UpdateEventConstants.REASON_PENALTY, data,
                                                       null, null);
                        break;
                    case REFEREES:
                        controller.sendDataUpdateEvent("Import", UpdateEventConstants.REASON_REFEREES_CHANGED, data, null,
                                                       null);
                        break;
                    case ZW_RESULTS:
                        controller.sendDataUpdateEvent("Import", UpdateEventConstants.REASON_POINTS_CHANGED, data, null,
                                                       null);
                        break;
                    default:
                        controller.sendDataUpdateEvent("Import", UpdateEventConstants.REASON_EVERYTHING_CHANGED, data, null,
                                                       null);
                        break;
                }
            }
        }
        return (data != null);
    }

    private class JTypeChooser extends WizardOptionPage {

        private final ImportExportMode mode;

        public JTypeChooser(ImportExportMode mode) {
            super(getWizard(), I18n.get("ChooseAType"), I18n.get("Import.ChooseAType.Information"),
                  ExportManager.NAMES);
            this.mode = mode;
            for (ImportExportTypes t : ImportExportTypes.values()) {
                boolean enabled = (mode == ImportExportMode.Normal) || (t == ImportExportTypes.TEAM_MEMBERS);
                setEnabled(t.getValue(), enabled && ImportManager.isEnabled(core.getWettkampf(), t));
            }
        }

        @Override
        public void update() {
            for (ImportExportTypes t : ImportExportTypes.values()) {
                boolean enabled = (mode == ImportExportMode.Normal) || (t == ImportExportTypes.TEAM_MEMBERS);
                setEnabled(t.getValue(), enabled && ImportManager.isEnabled(core.getWettkampf(), t));
            }
            super.update();
        }

        @Override
        public boolean leavePage(boolean forward) {
            selection.update(getSelectedImportType());
            return super.leavePage(forward);
        }
    }

    private class JFormatChooser extends WizardOptionPage implements PageSwitchListener {

        public JFormatChooser() {
            super(getWizard(), I18n.get("ChooseAFormat"), I18n.get("Import.ChooseAFormat.Information"),
                  ImportManager.getSupportedFormats());
            pageSwitch(true);
        }

        @Override
        public void pageSwitch(boolean forward) {
            if (getWizard().isCurrentPage(this)) {
                String[] names = ImportManager.getSupportedFormats();
                for (int x = 0; x < names.length; x++) {
                    setEnabled(x,
                               ImportManager.isSupported(names[x], getSelectedImportType()));
                }
            }
            getWizard().notifyUpdate();
        }
    }

    private ImportExportTypes getSelectedImportType() {
        return ImportExportTypes.getByValue(type.getSelectedIndex());
    }

    private class JFilePage extends AWizardPage implements UpdateListener, PageSwitchListener {

        JTextField filename = new JTextField();

        private final JPanel panel;

        public JFilePage() {
            super(I18n.get("ChooseAFile"), I18n.get("Import.ChooseAFile.Information"));
            FileAutoCompleter.addFileAutoCompleter(filename);

            panel = new JPanel(new FormLayout("4dlu,fill:default:grow,4dlu,fill:default,4dlu",
                                              "4dlu,fill:default:grow,fill:default,fill:default:grow,4dlu")) {
                @Override
                public void requestFocus() {
                    super.requestFocus();
                    EDTUtils.requestFocus(filename);
                }
            };

            panel.add(filename, CC.xy(2, 3));
            filename.addActionListener(_ -> update());
            filename.addKeyListener(new KeyAdapter() {

                @Override
                public void keyReleased(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        getWizard().pageSwitch(true);
                    } else {
                        update();
                    }
                }

                @Override
                public void keyTyped(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        getWizard().pageSwitch(true);
                    } else {
                        update();
                    }
                }
            });
            filename.addMouseListener(new MouseAdapter() {

                @Override
                public void mouseClicked(MouseEvent arg0) {
                    update();
                }

                @Override
                public void mouseExited(MouseEvent arg0) {
                    update();
                }

            });
            JButton button = new JButton("...");
            button.addActionListener(_ -> browseFile());
            panel.add(button, CC.xy(4, 3));
        }

        public String getText() {
            return filename.getText();
        }

        @Override
        public void pageSwitch(boolean forward) {
            updateSuffixes();
            update();
        }

        private void updateSuffixes() {
            String filename = this.filename.getText();
            String[] names = filename.split(";");
            for (int y = 0; y < names.length; y++) {
                String name = names[y].strip();
                if (!name.isEmpty()) {
                    name = ensureSuffix(name);
                }
                names[y] = name;
            }
            this.filename.setText(StringTools.concatenateFilenames(names));
        }

        private String ensureSuffix(String name) {
            String[] suffixes = ImportManager.getImporter(format.getSelectedItemname()).getSuffixes();
            boolean found = stream(suffixes).anyMatch(suffix -> name.toLowerCase().endsWith(suffix));
            if (!found) {
                int slash = name.indexOf(File.separator);
                int dot = name.indexOf('.');
                if (slash < dot) {
                    return name.substring(0, dot) + suffixes[0];
                }
            }
            return name;
        }

        @Override
        public void update() {
            if (getWizard().isCurrentPage(this)) {
                if (filename.getText().isBlank()) {
                    getWizard().setNextButtonEnabled(false);
                    getWizard().setFinishButtonEnabled(false);
                    return;
                }

                // Switch Next-Button
                boolean enabled = checkFiles();
                getWizard().setNextButtonEnabled(enabled);
                if (!enabled) {
                    getWizard().setFinishButtonEnabled(false);
                }
            }
        }

        private boolean checkFiles() {
            String name = filename.getText().trim();
            if (name.isEmpty()) {
                return false;
            }
            String[] names = name.split(";");
            if (names.length == 0) {
                return false;
            }
            if (!ImportManager.isMultifileImportAllowed(getSelectedImportType())) {
                if (names.length > 1) {
                    return false;
                }
            }
            for (String name1 : names) {
                boolean e = checkFile(name1.trim());
                if (!e) {
                    return false;
                }
            }
            return true;
        }

        private boolean checkFile(String name) {
            boolean enabled = hasMatchingSuffix(name);

            if (enabled) {
                File destfile = new File(name);
                if (destfile.exists() && destfile.isDirectory()) {
                    enabled = false;
                } else {
                    int i = name.lastIndexOf(File.separator);
                    if (i < 0) {
                        i = name.lastIndexOf("/");
                    }
                    if (i >= 0) {
                        String path = name.substring(0, i);
                        File dir = new File(path);
                        if ((!dir.exists()) || (!dir.isDirectory())) {
                            enabled = false;
                        }
                    }
                }
            }
            return enabled;
        }

        private boolean hasMatchingSuffix(String name) {
            boolean enabled = false;

            String[] suffixes = ImportManager.getImporter(format.getSelectedItemname()).getSuffixes();
            for (String suffixe : suffixes) {
                if (name.toLowerCase().endsWith(suffixe.toLowerCase())) {
                    enabled = true;
                    break;
                }
            }
            return enabled;
        }

        @Override
        public JComponent getPage() {
            return panel;
        }
    }

    private class JProgressPage extends AWizardPage implements PageSwitchListener, UpdateListener {

        private final JPanel panel;
        private final JTextArea text;

        public JProgressPage() {
            super(I18n.get("Progress"), I18n.get("Import.Progress.Information"));

            FormLayout layout = new FormLayout("4dlu,fill:default:grow,4dlu", "4dlu,fill:default:grow,4dlu");
            panel = new JPanel(layout);
            text = new JTextArea();
            text.setEditable(false);
            text.setAutoscrolls(true);
            text.setLineWrap(true);
            text.setFont(panel.getFont());
            text.setTabSize(2);
            JScrollPane scroller = new JScrollPane(text);
            scroller.setBorder(new ShadowBorder());

            panel.add(scroller, CC.xy(2, 2));
        }

        @Override
        public void pageSwitch(boolean forward) {
            if (!getWizard().isCurrentPage(this)) {
                return;
            }
            getWizard().setFinishButtonEnabled(false);
            if (!forward) {
                return;
            }
            updateWizardUI();
        }

        private void updateWizardUI() {
            if (getWizard().isCurrentPage(this)) {
                getWizard().setNextButtonEnabled(false);
            }

            text.setText("");

            results = null;
            String filename = file.getText().trim();
            if (!filename.isEmpty()) {
                Runnable r = new ImportRunner(startNewRun(), getSelectedImportType(), filename.split(";"),
                                              format.getSelectedItemname(), core.getWettkampf());
                new Thread(r, "ProgressPageUpdate").start();
            }
        }

        @Override
        public JComponent getPage() {
            return panel;
        }

        @Override
        public void update() {
        }

        private void insertText(int runId, String t) {
            EDTUtils.executeOnEDT(() -> {
                if (isCurrent(runId)) {
                    new TextRunnable(t).run();
                }
            });
        }

        private void accept(int runId, Object result) {
            if (!isCurrent(runId)) {
                return;
            }
            results = result;
            if (getWizard().isCurrentPage(this)) {
                getWizard().setNextButtonEnabled(results != null);
            }
        }

        private final class ImportRunner implements Runnable {

            private final int runId;
            private final ImportExportTypes importType;
            private final String[] filenames;
            private final String formatName;
            private final AWettkampf<?> wk;

            private ImportRunner(int runId, ImportExportTypes importType, String[] filenames, String formatName,
                                 AWettkampf<?> wk) {
                this.runId = runId;
                this.importType = importType;
                this.filenames = filenames;
                this.formatName = formatName;
                this.wk = wk;
            }

            @Override
            public void run() {
                Object result = importiere(JImportWizard.this,
                                             () -> ImportManager.importData(importType, filenames, formatName, wk,
                                                                            s -> insertText(runId, s)),
                                             () -> isCurrent(runId));
                EDTUtils.executeOnEDT(() -> accept(runId, result));
            }
        }

        private class TextRunnable implements Runnable {

            private final String t;

            public TextRunnable(String t) {
                this.t = t;
            }

            @Override
            public void run() {
                try {
                    if (text.getDocument().getLength() > 0) {
                        text.getDocument().insertString(text.getDocument().getLength(), "\n", null);
                    }
                    text.getDocument().insertString(text.getDocument().getLength(), t, null);
                    text.setCaretPosition(text.getDocument().getLength());
                } catch (BadLocationException e) {
                    log.warn("Problem while updating progress text", e);
                }
            }
        }
    }

    private class JImportPage extends AWizardPage implements PageSwitchListener, UpdateListener {

        private final JPanel panel;
        private final JList<ASchwimmer> data;
        private final JLabel amount;

        public JImportPage() {
            super(I18n.get("ImportData"), I18n.get("ImportData.Information"));

            FormLayout layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,4dlu",
                                               "4dlu,fill:default,4dlu,fill:default:grow,4dlu");
            panel = new JPanel(layout);
            amount = new JLabel();
            data = new JList<>();
            data.setCellRenderer(new SchwimmerListCellRenderer());
            DataTipManager.get().register(data);
            JScrollPane scroller = new JScrollPane(data);
            scroller.setBorder(new ShadowBorder());

            panel.add(amount, CC.xy(4, 2));
            panel.add(new JLabel(I18n.get("Amount")), CC.xy(2, 2));
            panel.add(scroller, CC.xyw(2, 4, 3, "fill,fill"));
        }

        @Override
        public void pageSwitch(boolean forward) {
            if (!getWizard().isCurrentPage(this)) {
                return;
            }
            updateDisplay(true);
        }

        private void updateDisplay(boolean message) {
            data.setListData(new ASchwimmer[0]);
            amount.setText("");

            AWettkampf<ASchwimmer> wk = core.getWettkampf();

            getWizard().setFinishButtonEnabled((results != null) && message);
            if (results == null) {
                return;
            }
            int selectedIndex = type.getSelectedIndex();
            if (selectedIndex < 0) {
                selectedIndex = 0;
            } else if (selectedIndex >= ImportExportTypes.values().length) {
                selectedIndex = ImportExportTypes.values().length - 1;
            }
            switch (ImportExportTypes.getByValue(selectedIndex)) {
                case REGISTRATION: {
                    @SuppressWarnings("unchecked")
                    LinkedList<ASchwimmer> r = (LinkedList<ASchwimmer>) results;
                    ListIterator<ASchwimmer> li = r.listIterator();
                    while (li.hasNext()) {
                        boolean added = wk.addSchwimmer(li.next());
                        assert added;
                    }
                    li = r.listIterator();
                    while (li.hasNext()) {
                        wk.removeSchwimmer(li.next());
                    }
                    data.setListData(r.toArray(new ASchwimmer[0]));
                    amount.setText("" + r.size());
                    break;
                }
                case REGISTRATION_UPDATE: {
                    @SuppressWarnings("unchecked")
                    LinkedList<ASchwimmer> r = (LinkedList<ASchwimmer>) results;
                    data.setListData(r.toArray(new ASchwimmer[0]));
                    amount.setText("" + r.size());
                    break;
                }
                case TEAM_MEMBERS: {
                    displayTeamMembers(wk);
                    break;
                }
                case STARTERS: {
                    displayStarters(wk);
                    break;
                }
                case ZW_RESULTS: {
                    @SuppressWarnings("unchecked")
                    Hashtable<ZWStartnummer, Double> names = (Hashtable<ZWStartnummer, Double>) results;
                    Enumeration<ZWStartnummer> sns = names.keys();
                    LinkedList<ASchwimmer> r = new LinkedList<>();
                    while (sns.hasMoreElements()) {
                        r.addLast(SearchUtils.getSchwimmer(wk, sns.nextElement().getStartnummer()));
                    }
                    data.setListData(r.toArray(new ASchwimmer[0]));
                    amount.setText("" + r.size());
                    break;
                }
                default:
            }
        }

        private void displayStarters(AWettkampf<ASchwimmer> wk) {
        }

        private void displayTeamMembers(AWettkampf<ASchwimmer> wk) {
            TeamMembersImportDto teamMembers = (TeamMembersImportDto) results;
            Hashtable<String, Teammember> names = teamMembers.teamMembers();
            Enumeration<String> sns = names.keys();
            LinkedList<ASchwimmer> r = new LinkedList<>();
            HashSet<Integer> foundSN = new HashSet<>();
            while (sns.hasMoreElements()) {
                String snText = sns.nextElement();
                int sn = Integer.parseInt(snText.substring(0, snText.length() - 1));
                if (!foundSN.contains(sn)) {
                    r.addLast(SearchUtils.getSchwimmer(wk, sn));
                    foundSN.add(sn);
                }
            }
            data.setListData(r.toArray(new ASchwimmer[0]));
            amount.setText("" + r.size());
        }

        @Override
        public JComponent getPage() {
            return panel;
        }

        @Override
        public void update() {
            updateDisplay(false);
        }
    }

    @Override
    public void cancel() {
        setVisible(false);
    }

    static Object importiere(Window parent, Callable<Object> importCall, BooleanSupplier display) {
        try {
            return importCall.call();
        } catch (TableEntryException tee) {
            if (display.getAsBoolean()) {
                DialogUtils.warn(parent, getEntryErrorTitle(tee), tee.getData(), null);
            }
        } catch (TableFormatException tfe) {
            if (display.getAsBoolean()) {
                String sb = I18n.get("TheFollowingRequiredFieldsWereNotFound") +
                        ImportUtils.indizesToNames(tfe.getData(), "");
                DialogUtils.warn(parent, I18n.get("Error"), sb, I18n.get("CheckColumnheaders"));
            }
        } catch (TableException e) {
            log.info("Problem while importing data", e);
            if (display.getAsBoolean()) {
                DialogUtils.warn(parent, I18n.get("Error"), e.getMessage(), I18n.get("CheckFile"));
            }
        } catch (NotSupportedException | NotEnabledException e) {
            log.info("Problem while importing data", e);
            if (display.getAsBoolean()) {
                DialogUtils.warn(parent, I18n.get("Error"), e.toString(), null);
            }
        } catch (IOException e) {
            log.info("Problem while importing data", e);
            if (display.getAsBoolean()) {
                DialogUtils.warn(parent, I18n.get("Error"), I18n.get("ReadErrorOccured"), I18n.get("CheckFile"));
            }
        } catch (OldExcelFormatException | LeftoverDataException old) {
            log.info("Problem while importing data", old);
            if (display.getAsBoolean()) {
                DialogUtils.warn(parent, I18n.get("Error"), I18n.get("ReadErrorOccured"),
                                 I18n.get("OldFileExcelFormat"));
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new UndeclaredThrowableException(e);
        }
        return null;
    }

    static String getEntryErrorTitle(TableEntryException tee) {
        String cell = StringTools.getCellName(tee.getSheet(), tee.getRow(), tee.getColumn());
        if (tee.getFile() == null) {
            return I18n.get("EntryError", cell);
        }
        return I18n.get("EntryErrorInFile", cell, new File(tee.getFile()).getName());
    }

}
