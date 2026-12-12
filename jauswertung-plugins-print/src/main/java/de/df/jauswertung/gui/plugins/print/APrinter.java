package de.df.jauswertung.gui.plugins.print;

import java.awt.print.Printable;
import java.util.function.Consumer;

import javax.swing.JButton;

import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.print.PrintExecutor;

/**
 * Printer whose print and preview read their options once on the EDT ({@link #captureState()}) and build the
 * printout in the background only from that state ({@link #create(Object)}).
 *
 * @param <S> the options of one printout
 */
abstract class APrinter<S> implements Printer {

    enum Ausgabe {
        DRUCK,
        VORSCHAU
    }

    protected final IPluginManager controller;
    private final String jobname;

    protected APrinter(IPluginManager controller, String jobname) {
        this.controller = controller;
        this.jobname = jobname;
    }

    /**
     * Uses {@link #getName()} as the name of the print job.
     */
    protected APrinter(IPluginManager controller) {
        this(controller, null);
    }

    private String jobname() {
        return jobname == null ? getName() : jobname;
    }

    /**
     * Reads the options of the printout from the widgets. Runs on the EDT.
     */
    protected abstract S captureState();

    /**
     * Builds the printout. Runs in the background and must not touch Swing widgets.
     */
    protected abstract Printable create(S state);

    /**
     * Determines the state of one print or preview and hands it to {@code weiter}; not calling it cancels the
     * output. Override to ask the user first, e.g. in a selection dialog.
     */
    protected void requestState(Ausgabe ausgabe, Consumer<S> weiter) {
        weiter.accept(captureState());
    }

    final void print() {
        requestState(Ausgabe.DRUCK, this::print);
    }

    final void preview() {
        requestState(Ausgabe.VORSCHAU, this::preview);
    }

    final void print(S state) {
        PrintExecutor.print(() -> create(state), jobname(), true, controller.getWindow());
    }

    final void preview(S state) {
        PrintExecutor.preview(controller.getWindow(), () -> create(state), jobname(), IconManager.getIconBundle(),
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
