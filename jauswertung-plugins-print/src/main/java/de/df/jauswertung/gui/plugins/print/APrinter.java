package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.List;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.laufliste.OWSelection;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.EditMode;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jauswertung.gui.util.JWarnsymbolPanel;
import de.df.jauswertung.gui.util.OWUtils;
import de.df.jauswertung.util.ResultUtils;
import de.df.jutils.gui.layout.FormLayoutUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.print.PrintExecutor;

/**
 * Printer whose print and preview read their selection once on the EDT ({@link #captureSelection()}) and build the
 * printout in the background only from that selection ({@link #create(Object)}). Printers that ask in a dialog
 * complete the selection in {@link #requestSelection(Ausgabe, Consumer)}; only that selection is valid for
 * {@code create}.
 *
 * @param <S> the selection of one printout
 */
abstract class APrinter<S> implements Printer {

    enum Symbol {
        FILTER,
        UNVOLLSTAENDIG
    }

    enum Ausgabe {
        DRUCK,
        VORSCHAU
    }

    protected final IPluginManager controller;
    protected final SessionPlugin core;
    private final String jobname;
    private final JButton printButton;
    private final JButton previewButton;
    private final JLabel filterSymbol;
    private final JLabel unvollstaendigSymbol;
    private JPanel panel;

    protected APrinter(IPluginManager controller, SessionPlugin core, String jobname) {
        this.controller = controller;
        this.core = core;
        this.jobname = jobname;
        printButton = new JButton(I18n.get("Print"), IconManager.getSmallIcon("print"));
        printButton.addActionListener(e -> print());
        previewButton = new JButton(I18n.get("Preview"));
        previewButton.addActionListener(e -> preview());
        filterSymbol = symbol("filter", "InputFiltered");
        unvollstaendigSymbol = symbol("warn", "InputNotComplete");
    }

    private static JLabel symbol(String icon, String hinweis) {
        JLabel label = new JLabel(IconManager.getSmallIcon(icon));
        label.setToolTipText(I18n.get(hinweis));
        label.setVisible(false);
        return label;
    }

    /**
     * Uses {@link #getName()} as the name of the print job.
     */
    protected APrinter(IPluginManager controller, SessionPlugin core) {
        this(controller, core, null);
    }

    /**
     * For printers of empty forms, which need no competition.
     */
    protected APrinter(IPluginManager controller, String jobname) {
        this(controller, null, jobname);
    }

    private String jobname() {
        return jobname == null ? getName() : jobname;
    }

    /**
     * Reads the selection of the printout from the widgets. Runs on the EDT.
     */
    protected abstract S captureSelection();

    /**
     * Builds the printout. Runs in the background and must not touch Swing widgets.
     */
    protected abstract Printable create(S selection);

    /**
     * Determines the selection of one print or preview and hands it to {@code weiter}; not calling it cancels the
     * output. Override to ask the user first, e.g. in a selection dialog.
     */
    protected void requestSelection(Ausgabe ausgabe, Consumer<S> weiter) {
        weiter.accept(captureSelection());
    }

    /**
     * In a heat-based competition the user first chooses the rounds; {@code mitRunden} adds them to the selection read
     * from the widgets. Otherwise the selection read from the widgets is used.
     */
    protected final void requestSelectionJeRunde(Ausgabe ausgabe, Consumer<S> weiter,
            BiFunction<S, OWSelection[], S> mitRunden) {
        S selection = captureSelection();
        if (!core.getWettkampf().isHeatBased()) {
            weiter.accept(selection);
            return;
        }
        waehleRunden(runden -> weiter.accept(mitRunden.apply(selection, runden)));
    }

    protected final void waehleRunden(Consumer<OWSelection[]> weiter) {
        waehleRunden(I18n.get("SelectHeatlist"), I18n.get("SelectHeatlistToPrint"), weiter);
    }

    protected final void waehleRunden(String titel, String text, Consumer<OWSelection[]> weiter) {
        OWUtils.showRoundMultiSelector(controller.getWindow(), core.getWettkampf(), titel, text, EditMode.READ,
                runden -> {
                    if (runden != null && runden.length > 0) {
                        weiter.accept(runden);
                    }
                });
    }

    protected final OWSelection[] inRundenfolge(OWSelection[] runden) {
        Regelwerk regelwerk = core.getWettkampf().getRegelwerk();
        OWSelection[] sortiert = runden.clone();
        Arrays.sort(sortiert, Comparator.comparingInt(regelwerk::getRundenId));
        return sortiert;
    }

    /**
     * Subclasses may override this, e.g. to change the scoring; {@link #createCompetitionsFor(OWSelection[])} builds
     * every round with it.
     */
    protected <T extends ASchwimmer> AWettkampf<T> createCompetitionFor(OWSelection runde) {
        AWettkampf<T> wk = core.getWettkampf();
        return ResultUtils.createCompetitionFor(wk, runde);
    }

    @SuppressWarnings("rawtypes")
    protected final AWettkampf[] createCompetitionsFor(OWSelection[] runden) {
        AWettkampf[] wettkaempfe = new AWettkampf[runden.length];
        for (int x = 0; x < runden.length; x++) {
            wettkaempfe[x] = createCompetitionFor(runden[x]);
        }
        return wettkaempfe;
    }

    final void print() {
        requestSelection(Ausgabe.DRUCK, this::print);
    }

    final void preview() {
        requestSelection(Ausgabe.VORSCHAU, this::preview);
    }

    final void print(S selection) {
        PrintExecutor.print(() -> create(selection), jobname(), true, controller.getWindow());
    }

    final void preview(S selection) {
        PrintExecutor.preview(controller.getWindow(), () -> create(selection), jobname(), IconManager.getIconBundle(),
                IconManager.getTitleImages());
    }

    /**
     * The icons this printer switches with {@link #zeigeFilter(boolean)} and {@link #zeigeUnvollstaendig(boolean)};
     * only these take room in the panel.
     */
    protected Set<Symbol> getSymbole() {
        return EnumSet.noneOf(Symbol.class);
    }

    /**
     * The printer's own controls, shown in this order between the filter and incomplete icons and the preview and print
     * buttons.
     */
    protected List<JComponent> getBedienelemente() {
        return List.of();
    }

    @Override
    public final JPanel getPanel() {
        if (panel == null) {
            panel = createPanel();
        }
        return panel;
    }

    private JPanel createPanel() {
        List<JComponent> elemente = new ArrayList<>();
        Set<Symbol> symbole = getSymbole();
        if (symbole.contains(Symbol.FILTER)) {
            elemente.add(filterSymbol);
        }
        if (symbole.contains(Symbol.UNVOLLSTAENDIG)) {
            elemente.add(unvollstaendigSymbol);
        }
        elemente.addAll(getBedienelemente());
        elemente.add(previewButton);
        elemente.add(printButton);
        JPanel result = new JWarnsymbolPanel(
                new FormLayout(FormLayoutUtils.createLayoutString(elemente.size(), 4, "4dlu:grow", "4dlu"),
                        FormLayoutUtils.createLayoutString(1)));
        for (int x = 0; x < elemente.size(); x++) {
            result.add(elemente.get(x), CC.xy(2 + 2 * x, 2));
        }
        return result;
    }

    protected final JButton getPrintButton() {
        return printButton;
    }

    protected final JButton getPreviewButton() {
        return previewButton;
    }

    protected final void zeigeFilter(boolean filter) {
        filterSymbol.setVisible(filter);
    }

    protected final void zeigeUnvollstaendig(boolean unvollstaendig) {
        unvollstaendigSymbol.setVisible(unvollstaendig);
    }

    protected final void setAusgabeMoeglich(boolean moeglich) {
        printButton.setEnabled(moeglich);
        previewButton.setEnabled(moeglich);
    }
}
