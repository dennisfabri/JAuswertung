package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComponent;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.laufliste.OWSelection;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.print.SprecherlistePrintable;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.printables.MultiplePrintable;

abstract class ALauflistenPrinter extends APrinter<ALauflistenPrinter.Optionen> {

    private JCheckBox comments;

    private final boolean showTimes;
    private final boolean notizspalteWaehlbar;

    public ALauflistenPrinter(IPluginManager window, SessionPlugin plugin, boolean showTimes, boolean allowNoteSelection) {
        super(window, plugin);

        this.showTimes = showTimes;
        this.notizspalteWaehlbar = allowNoteSelection;

        initGUI();
    }

    private void initGUI() {
        comments = new JCheckBox(I18n.get("ColumnForNotes"));

        comments.setEnabled(false);
        setAusgabeMoeglich(false);
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        return notizspalteWaehlbar ? List.of(comments) : List.of();
    }

    @SuppressWarnings("rawtypes")
    private void checkLaufliste() {
        AWettkampf wk = core.getWettkampf();

        boolean b = wk.hasSchwimmer() && wk.hasLaufliste();
        comments.setEnabled(b);
        setAusgabeMoeglich(b);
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

    record Optionen(OWSelection[] runden, boolean notizen) {
    }

    @Override
    protected Optionen captureSelection() {
        return new Optionen(null, comments.isSelected());
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        requestSelectionJeRunde(ausgabe, weiter, (optionen, runden) -> new Optionen(runden, optionen.notizen()));
    }

    @Override
    protected Printable create(Optionen selection) {
        if (selection.runden() == null) {
            return getPrintable(core.getWettkampf(), getName(), selection.notizen(), false, showTimes);
        }
        return getPrintable(createCompetitionsFor(inRundenfolge(selection.runden())), getName(), selection.notizen(),
                false, showTimes);
    }
}
