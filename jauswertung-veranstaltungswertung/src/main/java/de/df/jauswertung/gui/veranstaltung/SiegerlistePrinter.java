package de.df.jauswertung.gui.veranstaltung;

import java.awt.Color;
import java.awt.Font;
import java.awt.print.Printable;
import java.text.MessageFormat;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.veranstaltung.Veranstaltung;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.util.GesamtwertungSchwimmer;
import de.df.jauswertung.util.GesamtwertungWettkampf;
import de.df.jauswertung.print.PseudoTable;
import de.df.jutils.gui.jtable.ExtendedTableModel;
import de.df.jutils.gui.layout.FormLayoutUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.api.PrintableCreator;
import de.df.jutils.print.printables.ComponentListPrintable;
import de.df.jutils.print.printables.EmptyPrintable;
import de.df.jutils.print.printables.HeaderFooterPrintable;
import de.df.jutils.print.printables.MultiplePrintable;
import de.df.jutils.util.StringTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class SiegerlistePrinter implements Printer {

    private JButton resultpreview;
    private JButton resultprint;
    JComboBox<String> resultmodus;
    private JPanel panel;

    final Ausgabekontext parent;

    public SiegerlistePrinter(Ausgabekontext parent) {
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        resultpreview = new JButton(I18n.get("Preview"));
        resultpreview.addActionListener(e -> {
            preview();
        });
        resultprint = new JButton(I18n.get("Print"));
        resultprint.addActionListener(e -> {
            print();
        });
        resultmodus = new JComboBox<>(new String[] { I18n.get("Organisation"), I18n.get("Qualifikationsebene") });

        panel = new JPanel(
                new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                        FormLayoutUtils.createLayoutString(1, 4, 0)));

        panel.add(new JLabel(I18n.get("Print.WertungNach")), CC.xy(2, 2));
        panel.add(resultmodus, CC.xy(4, 2));
        panel.add(resultpreview, CC.xy(6, 2));
        panel.add(resultprint, CC.xy(8, 2));
    }

    private static Printable getPrintable(GesamtwertungWettkampf gwk, String left, String right, String title, Font f) {
        GesamtwertungSchwimmer[] schwimmer = gwk.getResult();

        int max = -1;

        int place = 0;
        double points = Double.MAX_VALUE;

        for (int z = 0; z < schwimmer.length; z++) {
            if (schwimmer[z].getPunkte() < points - 0.001) {
                place++;
                points = schwimmer[z].getPunkte();
            }
            if ((place > 0) && (place <= 3))
                max = z;
        }

        place = 0;
        points = Double.MAX_VALUE;
        if (max >= 0) {
            max++;
            Object[][] data = new Object[max][3];
            for (int z = 0; z < max; z++) {
                if (schwimmer[z].getPunkte() < points - 0.001) {
                    place++;
                    points = schwimmer[z].getPunkte();
                }
                data[z][0] = place + " ";
                data[z][1] = " " + schwimmer[z].getName() + " ";
                data[z][2] = StringTools.punkteString(schwimmer[z].getPunkte(), false) + "  ";
            }
            ExtendedTableModel etm = new ExtendedTableModel(data,
                    new String[] { I18n.get("Rank"), I18n.get("Name"), I18n.get("Points") });
            etm.setColumnAlignments(new int[] { SwingConstants.RIGHT, SwingConstants.LEFT, SwingConstants.RIGHT });
            JComponent parts = getResults(etm);

            Printable p = new ComponentListPrintable(false, parts);

            HeaderFooterPrintable hfp = new HeaderFooterPrintable(p, new MessageFormat(title), null, f);
            hfp.setHeader(new MessageFormat(left), HeaderFooterPrintable.LEFT);
            hfp.setHeader(new MessageFormat(right), HeaderFooterPrintable.RIGHT);
            return PrintManager.getFinalPrintable(hfp, new Date(), (String) null, title);
        }

        return EmptyPrintable.Instance;
    }

    private static JComponent getResults(ExtendedTableModel etm) {
        return EDTUtils.executeOnEDTwithReturn(() -> createResults(etm));
    }

    private static JComponent createResults(ExtendedTableModel etm) {

        JLabel title = new JLabel(etm.getName());
        title.setFont(PrintManager.getFont());

        FormLayout layout = new FormLayout(FormLayoutUtils.createGrowingLayoutString(1),
                "0dlu,fill:default,1dlu,fill:default,2dlu");
        JComponent c = new JPanel(layout);
        c.setBackground(Color.WHITE);
        c.setForeground(Color.BLACK);

        c.add(title, CC.xy(2, 2, "center,center"));
        c.add(PseudoTable.create(etm, PrintManager.getFont(), PseudoTable.NO_HIDDEN_COLUMN), CC.xy(2, 4));

        return c;
    }

    private Printable getPrintable(Veranstaltung vs, boolean gliederungen, Font f) {
        String title = gliederungen ? vs.getTitleOrganization() : vs.getTitleQualifikationsebene();
        return getPrintable(vs, VeranstaltungsUtils.veranstaltung2Wettkampf(vs, gliederungen, true), title, f);
    }

    Printable getPrintable(Veranstaltung vs, AWettkampf[] wks, String title, Font f) {
        MultiplePrintable mp = new MultiplePrintable();
        for (AWettkampf wk : wks) {
            if (wk.hasSchwimmer()) {
                mp.add(getPrintable(vs, wk, title, f));
            }
        }
        return mp;
    }

    @SuppressWarnings("rawtypes")
    Printable getPrintable(Veranstaltung vs, AWettkampf wk, String title, Font f) {
        if (f != null) {
            PrintManager.setFont(f);
        }

        if (!wk.getRegelwerk().hasGesamtwertung()) {
            return EmptyPrintable.Instance;
        }
        return getPrintable(new GesamtwertungWettkampf(wk), vs.getName(), vs.getLocationAndDate(), title, f);
        // return PrintManager.getFinalPrintable(p, new Date(), vs.getName(),
        // I18n
        // .get("GroupEvaluation"));
    }

    @Override
    public String getName() {
        return I18n.get("ListOfMedals");
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    void print() {
        Veranstaltung vs = parent.getVeranstaltung();
        boolean gliederungen = resultmodus.getSelectedIndex() == 0;
        Font f = getSelectedFont();
        PrintExecutor.print(() -> getPrintable(vs, gliederungen, f), I18n.get("GroupEvaluation"),
                parent.getWindow());
    }

    void preview() {
        parent.getWindow().setEnabled(false);
        PrintableCreator pc = new SiegerlistePrintableCreator();
        parent.getWindow().setEnabled(true);
        PrintExecutor.preview(parent.getWindow(), pc, I18n.get("GroupEvaluation"), IconManager.getIconBundle(),
                IconManager.getTitleImages());
    }

    Font getSelectedFont() {
        Font font = parent.getSelectedFont();
        if (font != null) {
            font = font.deriveFont(font.getSize2D() * 2);
        }
        return font;
    }

    private final class SiegerlistePrintableCreator implements PrintableCreator {
        private final Logger log = LoggerFactory.getLogger(SiegerlistePrintableCreator.class);

        @SuppressWarnings("rawtypes")
        private final AWettkampf[] wks;
        private final Veranstaltung vs;
        private final String t;
        private final Font f;

        public SiegerlistePrintableCreator() {
            long start = System.currentTimeMillis();
            vs = parent.getVeranstaltung();
            log.debug("Siegerliste: Veranstaltung after {} ms", (System.currentTimeMillis() - start));
            start = System.currentTimeMillis();
            boolean gliederungen = resultmodus.getSelectedIndex() == 0;
            wks = VeranstaltungsUtils.veranstaltung2Wettkampf(vs, gliederungen, true);
            log.debug("Winner list: competitions collected after {} ms", (System.currentTimeMillis() - start));
            start = System.currentTimeMillis();
            f = getSelectedFont();
            log.debug("Siegerliste: Font after {} ms", (System.currentTimeMillis() - start));
            t = gliederungen ? vs.getTitleOrganization() : vs.getTitleQualifikationsebene();
            log.debug("Siegerliste: Title after {} ms", (System.currentTimeMillis() - start));
        }

        @Override
        public Printable create() {
            return getPrintable(vs, wks, t, f);
        }
    }
}