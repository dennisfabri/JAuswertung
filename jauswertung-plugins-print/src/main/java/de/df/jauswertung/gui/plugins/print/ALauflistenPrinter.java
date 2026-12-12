package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.laufliste.OWSelection;
import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.EditMode;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.OWUtils;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.print.SprecherlistePrintable;
import de.df.jauswertung.util.ResultUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PrintManager;
import de.df.jutils.print.printables.MultiplePrintable;

abstract class ALauflistenPrinter extends APrinter<ALauflistenPrinter.Optionen> {

    CorePlugin core;

    private JPanel panel;
    private JButton print;
    private JButton preview;
    private JCheckBox comments;

    private final boolean showTimes;

    public ALauflistenPrinter(IPluginManager window, CorePlugin plugin, boolean showTimes, boolean allowNoteSelection) {
        super(window);
        core = plugin;

        this.showTimes = showTimes;

        initGUI(allowNoteSelection);
    }

    private void initGUI(boolean allowNoteSelection) {
        FormLayout layout = new FormLayout("4dlu:grow,fill:default,4dlu,fill:default,4dlu,fill:default,4dlu",
                                           "4dlu,fill:default,4dlu");
        panel = new JPanel(layout);

        print = createPrintButton();
        preview = createPreviewButton();
        comments = new JCheckBox(I18n.get("ColumnForNotes"));

        comments.setEnabled(false);
        print.setEnabled(false);
        preview.setEnabled(false);

        if (allowNoteSelection) {
            panel.add(comments, CC.xy(2, 2));
        }
        panel.add(preview, CC.xy(4, 2));
        panel.add(print, CC.xy(6, 2));
    }

    @SuppressWarnings("rawtypes")
    private void checkLaufliste() {
        AWettkampf wk = core.getWettkampf();

        boolean b = wk.hasSchwimmer() && wk.hasLaufliste();
        comments.setEnabled(b);
        print.setEnabled(b);
        preview.setEnabled(b);
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkLaufliste();
    }

    Printable getPrintable(AWettkampf<?>[] wkx, String header, boolean withComments, boolean withDisciplines, boolean withTimes) {
        ArrayList<Printable> px = new ArrayList<>();
        for (AWettkampf<?> wk : wkx) {
            px.add(getPrintable(wk, header, withComments, withDisciplines, withTimes));
        }
        return new MultiplePrintable(px);
    }

    protected <T extends ASchwimmer> Printable getPrintable(AWettkampf<T> wk, String header, boolean withComments, boolean withDisciplines, boolean withTimes) {
        Printable p = new SprecherlistePrintable<T>(wk, withDisciplines, withTimes, false, withComments,
                                                    !PrintUtils.printOmitOrganisationForTeams,
                                                    PrintUtils.printYearOfBirth);
        return PrintManager.getFinalPrintable(PrintManager.getHeaderPrintable(p, header), wk.getLastChangedDate(), true,
                                              header);
    }

    <T extends ASchwimmer> AWettkampf<T> createCompetitionFor(OWSelection t) {
        AWettkampf<T> cwk = core.getWettkampf();
        return ResultUtils.createCompetitionFor(cwk, t);
    }

    @SuppressWarnings("unchecked")
    <T extends ASchwimmer> AWettkampf<T>[] getCompetitions(OWSelection[] t) {
        Arrays.sort(t, new Comparator<OWSelection>() {
            @Override
            public int compare(OWSelection o1, OWSelection o2) {
                AWettkampf<T> cwk = core.getWettkampf();
                int pos1 = cwk.getRegelwerk().getRundenId(o1);
                int pos2 = cwk.getRegelwerk().getRundenId(o2);
                return pos1 - pos2;
            }
        });

        ArrayList<AWettkampf<?>> wkx = new ArrayList<>();
        for (OWSelection s : t) {
            wkx.add(createCompetitionFor(s));
        }
        return wkx.toArray(new AWettkampf[wkx.size()]);
    }

    record Optionen(OWSelection[] runden, boolean notizen) {
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(null, comments.isSelected());
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        AWettkampf<?> wk = core.getWettkampf();
        if (!wk.isHeatBased()) {
            super.requestSelection(ausgabe, weiter);
            return;
        }
        Optionen optionen = captureSelection();
        OWUtils.showRoundMultiSelector(controller.getWindow(), wk, "Laufliste auswählen", "Laufliste zum Drucken auswählen", EditMode.READ, t -> {
            if (t != null && t.length > 0) {
                weiter.accept(new Optionen(t, optionen.notizen()));
            }
        });
    }

    @Override
    protected Printable create(Optionen selection) {
        if (selection.runden() == null) {
            return getPrintable(core.getWettkampf(), getName(), selection.notizen(), false, showTimes);
        }
        return getPrintable(getCompetitions(selection.runden()), getName(), selection.notizen(), false, showTimes);
    }
}
