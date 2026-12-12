package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.laufliste.OWSelection;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.*;
import de.df.jauswertung.print.PrintUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.JTablePrintable;
import de.df.jutils.print.printables.MultiplePrintable;

class LaufergebnissePrinter extends APrinter<OWSelection[]> {

    private JPanel panel;
    private JButton print;
    private JButton preview;

    public LaufergebnissePrinter(IPluginManager window, CorePlugin plugin) {
        super(window, plugin, I18n.get("Laufzeiten"));
        initGUI();
    }

    private void initGUI() {
        FormLayout layout = new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu", "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        print = createPrintButton();
        preview = createPreviewButton();

        print.setEnabled(false);
        preview.setEnabled(false);

        panel.add(preview, CC.xy(2, 2));
        panel.add(print, CC.xy(4, 2));
    }

    @SuppressWarnings("rawtypes")
    private void checkLaufliste() {
        AWettkampf wk = core.getWettkampf();

        boolean b = wk.hasSchwimmer() && wk.hasLaufliste();
        print.setEnabled(b);
        preview.setEnabled(b);
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public String getName() {
        return I18n.get("Laufzeiten");
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkLaufliste();
    }

    static <T extends ASchwimmer> Printable getPrintable(AWettkampf<T>[] wkx) {
        ArrayList<Printable> px = new ArrayList<>();
        for (AWettkampf wk : wkx) {
            px.add(getPrintable(wk));
        }
        return new MultiplePrintable(px);
    }

    static <T extends ASchwimmer> Printable getPrintable(AWettkampf<T> wk) {
        JTable table = TableHeatUtils.getLaufzeiten(wk, PrintUtils.printEmptyLanes);
        Printable p = PrintManager.getPrintable(table, (String) null, JTablePrintable.OPT_ALL, true, true);
        return PrintManager.getFinalPrintable(p, wk.getLastChangedDate(), I18n.get("Laufzeiten"),
                I18n.get("Laufzeiten"));
    }

    @Override
    protected OWSelection[] captureSelection() {
        return null;
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<OWSelection[]> weiter) {
        requestSelectionJeRunde(ausgabe, weiter, (keine, runden) -> runden);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected Printable create(OWSelection[] selection) {
        if (selection == null) {
            return getPrintable(core.getWettkampf());
        }
        return getPrintable((AWettkampf<ASchwimmer>[]) createCompetitionsFor(selection));
    }
}
