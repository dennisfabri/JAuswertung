package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.function.Consumer;

import javax.swing.JButton;

import de.df.jauswertung.gui.plugins.CorePlugin;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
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

    enum Ausgabe {
        DRUCK,
        VORSCHAU
    }

    protected final IPluginManager controller;
    protected final CorePlugin core;
    private final String jobname;

    protected APrinter(IPluginManager controller, CorePlugin core, String jobname) {
        this.controller = controller;
        this.core = core;
        this.jobname = jobname;
    }

    /**
     * Uses {@link #getName()} as the name of the print job.
     */
    protected APrinter(IPluginManager controller, CorePlugin core) {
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

    protected final JButton createPrintButton() {
        JButton button = new JButton(I18n.get("Print"), IconManager.getSmallIcon("print"));
        button.addActionListener(e -> print());
        return button;
    }

    protected final JButton createPreviewButton() {
        JButton button = new JButton(I18n.get("Preview"));
        button.addActionListener(e -> preview());
        return button;
    }
}
