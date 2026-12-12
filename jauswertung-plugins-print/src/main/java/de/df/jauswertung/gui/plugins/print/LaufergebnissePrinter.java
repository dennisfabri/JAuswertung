package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.List;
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
import de.df.jauswertung.util.ResultUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.JTablePrintable;
import de.df.jutils.print.printables.MultiplePrintable;

class LaufergebnissePrinter extends APrinter<OWSelection[]> {

    CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;

    public LaufergebnissePrinter(IPluginManager window, CorePlugin plugin) {
        super(window, I18n.get("Laufzeiten"));
        core = plugin;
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

    <T extends ASchwimmer> AWettkampf<T> createCompetitionFor(OWSelection t) {
        AWettkampf<T> cwk = core.getWettkampf();
        return ResultUtils.createCompetitionFor(cwk, t);
    }

    @Override
    protected OWSelection[] captureSelection() {
        return null;
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<OWSelection[]> weiter) {
        AWettkampf<?> wk = core.getWettkampf();
        if (!wk.isHeatBased()) {
            super.requestSelection(ausgabe, weiter);
            return;
        }
        OWUtils.showRoundMultiSelector(controller.getWindow(), wk, "Laufliste auswählen", "Laufliste zum Drucken auswählen",
                                       EditMode.READ, t -> {
                                           if (t != null && t.length > 0) {
                                               weiter.accept(t);
                                           }
                                       });
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    protected Printable create(OWSelection[] selection) {
        if (selection == null) {
            return getPrintable(core.getWettkampf());
        }
        List<AWettkampf> wkx = new ArrayList<>();
        for (OWSelection s : selection) {
            wkx.add(createCompetitionFor(s));
        }
        return getPrintable((AWettkampf<ASchwimmer>[]) wkx.toArray(new AWettkampf[wkx.size()]));
    }
}
