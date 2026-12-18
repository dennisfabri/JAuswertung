package de.df.jauswertung.gui.plugins.properties;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;
import de.df.jauswertung.daten.*;
import de.df.jauswertung.daten.laufliste.HeatsNumberingScheme;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.WrappingText;
import de.df.jauswertung.util.format.StartnumberFormatManager;
import de.df.jauswertung.web.iscupload.ISCUploadCredentialRepository;
import de.df.jauswertung.web.iscupload.ISCUploadCredentials;
import de.df.jutils.gui.JImagePanel;
import de.df.jutils.gui.JIntSpinner;
import de.df.jutils.gui.JWarningTextField;
import de.df.jutils.gui.border.BorderUtils;
import de.df.jutils.gui.layout.SimpleFormBuilder;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.UIUtils;
import de.df.jutils.gui.util.WindowUtils;
import de.df.jutils.gui.window.JOptionsDialog;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import java.awt.event.ActionListener;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Calendar;

import static de.df.jauswertung.daten.PropertyConstants.*;

public final class JPropertiesTabbedPane extends JTabbedPane {

    private static final int TEXT_COLUMNS = 40;
    private static final int SHORT_TEXT_ROWS = 1;
    private static final int INFOPAGE_ROWS = 10;

    private final ISCUploadCredentialRepository authKeys = new ISCUploadCredentialRepository();

    private JComboBox<Wettkampfart> art;
    private JWarningTextField name;
    private JWarningTextField shortname;
    private JTextArea location;
    private JTextArea organizer;
    private JTextArea ausrichter;
    private JWarningTextField date;
    private JWarningTextField begin;
    private JWarningTextField end;
    private JTextArea competitionOther;
    private JComboBox<String> nameRegistration;
    private JComboBox<String> printNamesInResults;
    private JComboBox<String> teammemberNames;
    private JComboBox<String> snFormat;
    private JComboBox<HeatsNumberingDisplay> heatNumberFormat;
    private JComboBox<String> printReferees;

    private String[] snFormats;

    private JComboBox<Integer> year;

    private JTextArea nameOfPool;
    private JTextArea depthOfPool;
    private JWarningTextField temperatureOfPool;
    private JWarningTextField poolLength;
    private JIntSpinner numberOfLanes;
    private JCheckBox elektronischeZeitnahme;
    private JTextArea manikin;
    private JTextArea locationOther;

    JTextArea infopage;

    JImagePanel image;

    JOptionsDialog dialog;

    private JWarningTextField edvNumber;
    private JWarningTextField competitionId;
    private JWarningTextField authKey;

    private JWarningTextField uploadId;
    private JIntSpinner uploadIndex;

    @SuppressWarnings("rawtypes")
    private AWettkampf wk;

    public JPropertiesTabbedPane(JOptionsDialog parent) {
        this.dialog = parent;
    }

    private void addChangeListeners() {
        ItemListener item = _ -> dialog.setChanged(true);

        DocumentListener doc = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                dialog.setChanged(true);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                insertUpdate(e);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                insertUpdate(e);
            }
        };

        ChangeListener change = _ -> dialog.setChanged(true);

        ActionListener action = _ -> dialog.setChanged(true);

        art.addItemListener(item);
        name.getDocument().addDocumentListener(doc);
        shortname.getDocument().addDocumentListener(doc);
        location.getDocument().addDocumentListener(doc);
        organizer.getDocument().addDocumentListener(doc);
        ausrichter.getDocument().addDocumentListener(doc);
        date.getDocument().addDocumentListener(doc);
        begin.getDocument().addDocumentListener(doc);
        end.getDocument().addDocumentListener(doc);
        competitionOther.getDocument().addDocumentListener(doc);

        nameRegistration.addItemListener(item);
        printNamesInResults.addActionListener(action);
        teammemberNames.addActionListener(action);
        snFormat.addActionListener(action);
        heatNumberFormat.addItemListener(item);
        year.addItemListener(item);
        printReferees.addActionListener(action);

        nameOfPool.getDocument().addDocumentListener(doc);
        depthOfPool.getDocument().addDocumentListener(doc);
        poolLength.getDocument().addDocumentListener(doc);
        temperatureOfPool.getDocument().addDocumentListener(doc);
        numberOfLanes.addChangeListener(change);
        elektronischeZeitnahme.addActionListener(action);
        manikin.getDocument().addDocumentListener(doc);

        infopage.getDocument().addDocumentListener(doc);

        image.addChangeListener(change);

        edvNumber.getDocument().addDocumentListener(doc);
        competitionId.getDocument().addDocumentListener(doc);
        authKey.getDocument().addDocumentListener(doc);

        uploadId.getDocument().addDocumentListener(doc);
        uploadIndex.addChangeListener(change);
    }

    private JTextArea createTextArea() {
        JTextArea ta = createWrappingTextArea(SHORT_TEXT_ROWS);
        WindowUtils.addTraversalKeys(ta);
        return ta;
    }

    private static JTextArea createWrappingTextArea(int rows) {
        JTextArea ta = new JTextArea(rows, TEXT_COLUMNS);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        return ta;
    }

    private static JTextArea framed(JTextArea ta) {
        ta.setBorder(UIManager.getBorder("TextField.border"));
        return ta;
    }

    private static JTextArea createInfoText(String text) {
        JTextArea info = WrappingText.create(text, TEXT_COLUMNS);
        info.setFocusable(false);
        info.setOpaque(false);
        info.setBorder(null);
        info.setFont(UIManager.getFont("Label.font"));
        return info;
    }

    private void init() {
        art = new JComboBox<>(Wettkampfart.values());
        name = new JWarningTextField();
        shortname = new JWarningTextField();
        location = createTextArea();
        organizer = createTextArea();
        ausrichter = createTextArea();
        date = new JWarningTextField();
        year = new JComboBox<>(createYears());
        begin = new JWarningTextField();
        end = new JWarningTextField();
        competitionOther = createTextArea();
        nameRegistration = new JComboBox<>(
                new String[]{I18n.get("TeammembersNamesOnly"), I18n.get("TeammembersStrict")});
        printNamesInResults = new JComboBox<>(
                new String[]{I18n.get("TeamnameOnly"), I18n.get("TeamnameAndMembers")});
        teammemberNames = new JComboBox<>(
                new String[]{I18n.get("TeammembersFullNames"), I18n.get("TeammembersShortNames")});

        snFormats = StartnumberFormatManager.getFormats();
        String[] formats = new String[snFormats.length];
        for (int x = 0; x < formats.length; x++) {
            String key = "Startnumberformat." + snFormats[x];
            formats[x] = I18n.get(key);
            if (formats[x].equals(key)) {
                formats[x] = snFormats[x];
            }
        }
        snFormat = new JComboBox<>(formats);
        heatNumberFormat = new JComboBox<>(HeatsNumberingDisplay.values());

        printReferees = new JComboBox<>(
                new String[]{I18n.get("Standard"), I18n.get("Compact"), I18n.get("VeryCompact")});

        nameOfPool = createTextArea();
        depthOfPool = createTextArea();
        poolLength = new JWarningTextField();
        temperatureOfPool = new JWarningTextField();
        numberOfLanes = new JIntSpinner(6, 1, 99, 1);
        elektronischeZeitnahme = new JCheckBox();
        manikin = createTextArea();
        manikin.addMouseListener(new ManikinMouseListener());
        locationOther = createWrappingTextArea(SHORT_TEXT_ROWS);

        infopage = createWrappingTextArea(INFOPAGE_ROWS);

        image = new JImagePanel();

        edvNumber = new JWarningTextField();
        competitionId = new JWarningTextField();
        authKey = new JWarningTextField();

        competitionId.setValidator(s -> s.isEmpty() || (s.length() >= 3 && s.length() <= 4) && s.matches("^\\d*$"));
        edvNumber.setValidator(s -> s.isEmpty() || s.length() == 7 && s.matches("^\\d*$"));
        authKey.setValidator(s -> s.isEmpty() || s.matches("[a-f0-9]{22}"));


        uploadId = new JWarningTextField();
        uploadId.setValidator(s -> s.isEmpty() || s.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$") || s.matches("^[0-9a-f]{32}$"));
        uploadIndex = new JIntSpinner(0, 0, 99, 1);

        name.setAutoSelectAll(true);
        shortname.setAutoSelectAll(true);
        date.setAutoSelectAll(true);
        begin.setAutoSelectAll(true);
        end.setAutoSelectAll(true);
        poolLength.setAutoSelectAll(true);
        temperatureOfPool.setAutoSelectAll(true);
        edvNumber.setAutoSelectAll(true);
        competitionId.setAutoSelectAll(true);
        authKey.setAutoSelectAll(true);

        uploadId.setAutoSelectAll(true);
    }

    private Integer[] createYears() {
        int min = 1999;
        int max = Calendar.getInstance().get(Calendar.YEAR) + 1;
        Integer[] data = new Integer[max - min + 1];
        for (int x = 0; x < max - min + 1; x++) {
            data[x] = min + x;
        }
        return data;
    }

    private JPanel createWettkampfPanel() {
        SimpleFormBuilder sfm = new SimpleFormBuilder();

        sfm.add(I18n.get("TypeOfCompetition"), art);
        sfm.add(I18n.get("Name"), name);
        sfm.add(I18n.get("Shortname"), shortname);
        sfm.add(I18n.get("Location"), framed(location), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("Organizer"), framed(organizer), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("Ausrichter"), framed(ausrichter), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("Date"), date);
        sfm.add(I18n.get("Begin"), begin);
        sfm.add(I18n.get("End"), end);
        sfm.add(I18n.get("Other"), framed(competitionOther), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("Year"), year);
        sfm.add(I18n.get("Startnumberformat"), snFormat);
        sfm.add(I18n.get("HeatsNumberingScheme"), heatNumberFormat);
        if (wk instanceof MannschaftWettkampf) {
            sfm.add(I18n.get("TeamnameModeLabel"), nameRegistration);
            sfm.add(I18n.get("PrintResults"), printNamesInResults);
            sfm.add(I18n.get("Teammembers"), teammemberNames);
        }
        sfm.add(I18n.get("PrintReferees"), printReferees);

        return sfm.getPanel();
    }

    private JPanel createOrtPanel() {
        SimpleFormBuilder sfm = new SimpleFormBuilder();

        sfm.add(I18n.get("NameOfPool"), framed(nameOfPool), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("DepthOfPool"), framed(depthOfPool), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("Poollength"), poolLength);
        sfm.add(I18n.get("NumberOfLanes"), numberOfLanes);
        sfm.add(I18n.get("ElektronischeZeitnahme"), elektronischeZeitnahme);
        sfm.add(I18n.get("Watertemperature"), temperatureOfPool);
        sfm.add(I18n.get("Puppenaufnahme"), framed(manikin), SimpleFormBuilder.GrowModel.Resize);
        sfm.add(I18n.get("Other"), framed(locationOther), SimpleFormBuilder.GrowModel.Resize);

        return sfm.getPanel();
    }

    private JPanel createInformationPanel() {
        FormLayout layout = new FormLayout("4dlu,fill:default:grow,4dlu", "4dlu,fill:default:grow,4dlu");
        JPanel p = new JPanel(layout);
        p.add(new JScrollPane(infopage), CC.xy(2, 2));
        return p;
    }

    private JPanel createUploadPanel() {
        FormLayout layout = new FormLayout("4dlu,fill:default:grow,4dlu", "4dlu,fill:default,4dlu,fill:default,4dlu");
        JPanel p = new JPanel(layout);

        p.add(addBorder(createISCPanel(), "ISCUpload"), CC.xy(2, 2));
        p.add(addBorder(createCompetitionDlrgNetPanel(), "competitions.dlrg.net"), CC.xy(2, 4));

        return p;
    }

    private JPanel addBorder(JPanel panel, String s) {
        Border border = BorderUtils.createLabeledBorder(I18n.get(s));
        panel.setBorder(border);
        return panel;
    }

    private JPanel createISCPanel() {
        SimpleFormBuilder sfm = new SimpleFormBuilder(true, false);

        sfm.add(I18n.get("CompetitionId"), competitionId);
        sfm.add(I18n.get("EDVNumber"), edvNumber);
        sfm.add(I18n.get("ISCUploadAuthKey"), authKey);
        sfm.addSpanning(createInfoText(I18n.get("ISCUploadAuthKey.Info")));

        return sfm.getPanel();
    }

    private JPanel createCompetitionDlrgNetPanel() {
        SimpleFormBuilder sfm = new SimpleFormBuilder(true, false);

        sfm.add(I18n.get("UploadId"), uploadId);
        sfm.add(I18n.get("Index"), uploadIndex);

        return sfm.getPanel();
    }

    private JImagePanel createImagePanel() {
        return image;
    }

    @SuppressWarnings("SynchronizeOnNonFinalField")
    public void apply() {
        synchronized (wk) {
            wk.setProperty(ART_DES_WETTKAMPFS, art.getSelectedItem());
            wk.setProperty(NAME, name.getText());
            wk.setProperty(SHORTNAME, shortname.getText());
            wk.setProperty(LOCATION, location.getText());
            wk.setProperty(ORGANIZER, organizer.getText());
            wk.setProperty(AUSRICHTER, ausrichter.getText());
            wk.setProperty(DATE, date.getText());
            wk.setProperty(YEAR_OF_COMPETITION, year.getSelectedItem());
            wk.setProperty(BEGIN, begin.getText());
            wk.setProperty(END, end.getText());
            wk.setProperty(OTHER_COMPETITION_INFO, competitionOther.getText());
            wk.setProperty(NAMENTLICHE_MELDUNG_STRIKT, nameRegistration.getSelectedIndex() == 1);
            wk.setProperty(RESULT_MULTILINE, printNamesInResults.getSelectedIndex() == 1);
            wk.setProperty(ALWAYS_SHOW_FULL_NAMES, teammemberNames.getSelectedIndex() == 0);
            wk.setProperty(STARTNUMBERFORMAT, snFormats[snFormat.getSelectedIndex()]);
            wk.setProperty(HEATS_NUMBERING_SCHEME, getHeatsNumberingScheme().getValue());
            wk.setProperty(PRINT_REFEREES_COMPACT, printReferees.getSelectedIndex());

            wk.setProperty(NAME_OF_POOL, nameOfPool.getText());
            wk.setProperty(DEPTH_OF_POOL, depthOfPool.getText());
            wk.setProperty(LENGTH_OF_POOL, poolLength.getText());
            wk.setProperty(HEATS_LANES, numberOfLanes.getInt());
            wk.setProperty(ELEKTRONISCHE_ZEITNAHME, elektronischeZeitnahme.isSelected());
            wk.setProperty(POSITION_OF_MANAKIN, manikin.getText());
            wk.setProperty(WATERTEMPERATURE, temperatureOfPool.getText());
            wk.setProperty(OTHER_LOCATION_INFO, locationOther.getText());

            wk.setProperty(INFOPAGE, infopage.getText());

            wk.setLogo(image.getImageData());

            wk.setProperty(ISC_RESULT_UPLOAD_EDVNUMBER, edvNumber.getText());
            wk.setProperty(ISC_RESULT_UPLOAD_COMPETITION_ID, competitionId.getText());

            wk.setProperty(UPLOAD_ID, uploadId.getText());
            wk.setProperty(UPLOAD_INDEX, uploadIndex.getInt());

            authKeys.putCredentials(new ISCUploadCredentials(wk.getStringProperty(ISC_RESULT_UPLOAD_EDVNUMBER),
                                                             wk.getStringProperty(ISC_RESULT_UPLOAD_COMPETITION_ID), authKey.getText()));
        }
    }

    private HeatsNumberingScheme getHeatsNumberingScheme() {
        HeatsNumberingDisplay scheme = (HeatsNumberingDisplay) heatNumberFormat.getSelectedItem();
        if (scheme == null) {
            return HeatsNumberingScheme.Standard;
        }
        return scheme.getScheme();
    }

    public void update(@SuppressWarnings("rawtypes") AWettkampf wettkampf) {
        if (wettkampf == null) {
            return;
        }
        // Make sure this happens only once!
        boolean change = false;
        synchronized (this) {
            if (wk != wettkampf) {
                change = true;
                wk = wettkampf;
            }
        }

        init();
        addChangeListeners();

        addTab(I18n.get("Competition"), UIUtils.surroundWithScroller(createWettkampfPanel(), false, true));
        addTab(I18n.get("LocationOfCompetition"), UIUtils.surroundWithScroller(createOrtPanel(), false, true));
        addTab(I18n.get("Infopage"), createInformationPanel());
        addTab(I18n.get("Logo"), createImagePanel());
        addTab(I18n.get("LiveUpload"), createUploadPanel());

        if (change) {
            art.setSelectedItem(wk.getProperty(ART_DES_WETTKAMPFS));
            name.setText(wk.getStringProperty(NAME));
            shortname.setText(wk.getStringProperty(SHORTNAME));
            location.setText(wk.getStringProperty(LOCATION));
            organizer.setText(wk.getStringProperty(ORGANIZER));
            ausrichter.setText(wk.getStringProperty(AUSRICHTER));
            date.setText(wk.getStringProperty(DATE));
            year.setSelectedItem(wk.getIntegerProperty(YEAR_OF_COMPETITION, Calendar.getInstance().get(Calendar.YEAR)));
            begin.setText(wk.getStringProperty(BEGIN));
            end.setText(wk.getStringProperty(END));
            competitionOther.setText(wk.getStringProperty(OTHER_COMPETITION_INFO));
            nameRegistration.setSelectedIndex(wk.getBooleanProperty(NAMENTLICHE_MELDUNG_STRIKT) ? 1 : 0);
            printNamesInResults.setSelectedIndex(wk.getBooleanProperty(RESULT_MULTILINE) ? 1 : 0);
            teammemberNames.setSelectedIndex(wk.getBooleanProperty(ALWAYS_SHOW_FULL_NAMES, true) ? 0 : 1);
            snFormat.setSelectedIndex(
                    StartnumberFormatManager.GetIndex(wk.getStringProperty(STARTNUMBERFORMAT, "Default")));
            heatNumberFormat.setSelectedIndex(getHeatsNumberingSchemeIndex(
                    wk.getStringProperty(HEATS_NUMBERING_SCHEME, HeatsNumberingScheme.Standard.getValue())));
            printReferees.setSelectedIndex(wk.getIntegerProperty(PRINT_REFEREES_COMPACT, 1));

            nameOfPool.setText(wk.getStringProperty(NAME_OF_POOL));
            depthOfPool.setText(wk.getStringProperty(DEPTH_OF_POOL));
            poolLength.setText(wk.getStringProperty(LENGTH_OF_POOL));
            numberOfLanes.setInt(wk.getIntegerProperty(HEATS_LANES));
            elektronischeZeitnahme.setSelected(wk.getBooleanProperty(ELEKTRONISCHE_ZEITNAHME));
            temperatureOfPool.setText(wk.getStringProperty(WATERTEMPERATURE));
            manikin.setText(wk.getStringProperty(POSITION_OF_MANAKIN));
            locationOther.setText(wk.getStringProperty(OTHER_LOCATION_INFO));

            infopage.setText(wk.getStringProperty(INFOPAGE));

            edvNumber.setText(wk.getStringProperty(PropertyConstants.ISC_RESULT_UPLOAD_EDVNUMBER));
            competitionId.setText(wk.getStringProperty(PropertyConstants.ISC_RESULT_UPLOAD_COMPETITION_ID));
            authKey.setText(authKeys.getCredentials(wk.getStringProperty(PropertyConstants.ISC_RESULT_UPLOAD_EDVNUMBER),
                                                    wk.getStringProperty(PropertyConstants.ISC_RESULT_UPLOAD_COMPETITION_ID)));

            uploadId.setText(wk.getStringProperty(UPLOAD_ID));
            uploadIndex.setInt(wk.getIntegerProperty(UPLOAD_INDEX));

            try {
                image.setImageData(wk.getLogo());
            } catch (Exception ex) {
                image.setImage(null);
                DialogUtils.warn(dialog, I18n.get("ProblemWithImage.Information"), I18n.get("ProblemWithImage"));
            }

            dialog.setChanged(false);
        }
    }

    private int getHeatsNumberingSchemeIndex(String scheme) {
        HeatsNumberingScheme[] values = HeatsNumberingScheme.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getValue().equalsIgnoreCase(scheme)) {
                return i;
            }
        }
        return 0;
    }

    class ManikinMouseListener extends MouseAdapter {

        private final ManikinIndividualPopup individualPopup = new ManikinIndividualPopup();
        private final ManikinTeamPopup teamPopup = new ManikinTeamPopup();

        @Override
        public void mousePressed(MouseEvent evt) {
            if (evt.isPopupTrigger()) {
                if (wk instanceof EinzelWettkampf) {
                    individualPopup.show(manikin, evt.getX(), evt.getY());
                } else {
                    teamPopup.show(manikin, evt.getX(), evt.getY());
                }
            }
        }

        @Override
        public void mouseReleased(MouseEvent evt) {
            mousePressed(evt);
        }
    }

    static void append(JTextArea pane, String id) {
        try {
            int pos = pane.getCaretPosition();
            if ((pos <= 0) || (pos > pane.getText().length())) {
                pos = pane.getText().length();
            }
            pane.getDocument().insertString(pos, id, null);
        } catch (BadLocationException ble) {
            throw new RuntimeException(ble);
        }
    }

    class ManikinIndividualPopup extends JPopupMenu {

        public ManikinIndividualPopup() {
            JMenuItem toptop = new JMenuItem(I18n.get("ManakinTopTop"));
            JMenuItem manikinTopBottom = new JMenuItem(I18n.get("ManakinTopBottom"));
            JMenuItem manikinBottomTop = new JMenuItem(I18n.get("ManakinBottomTop"));
            JMenuItem manikinBottomBottom = new JMenuItem(I18n.get("ManakinBottomBottom"));
            JMenuItem rescue = new JMenuItem(I18n.get("ManakinCombinedRescue"));
            toptop.addActionListener(_ -> append(manikin, I18n.get("ManakinTopTopText")));
            manikinTopBottom.addActionListener(_ -> append(manikin, I18n.get("ManakinTopBottomText")));
            manikinBottomTop.addActionListener(_ -> append(manikin, I18n.get("ManakinBottomTopText")));
            manikinBottomBottom.addActionListener(_ -> append(manikin, I18n.get("ManakinBottomBottomText")));
            rescue.addActionListener(_ -> append(manikin, I18n.get("ManakinCombinedRescueText")));

            add(toptop);
            add(manikinTopBottom);
            add(manikinBottomTop);
            add(manikinBottomBottom);
            add(rescue);
        }
    }

    class ManikinTeamPopup extends JPopupMenu {

        public ManikinTeamPopup() {
            JMenuItem top = new JMenuItem(I18n.get("ManakinTeamTop"));
            top.addActionListener(_ -> append(manikin, I18n.get("ManakinTeamTopText")));
            JMenuItem bottom = new JMenuItem(I18n.get("ManakinTeamBottom"));
            bottom.addActionListener(_ -> append(manikin, I18n.get("ManakinTeamBottomText")));

            add(top);
            add(bottom);
        }
    }
}
