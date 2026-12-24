package de.df.jauswertung.e2e;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.nio.file.Path;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.TimeWarnings;

/**
 * Base of the end-to-end tests: the running application and a fresh copy of a test competition per test.
 */
abstract class E2ETest {

    @TempDir
    Path directory;

    Anwendung app;

    /** A failed test must not leave a modal window behind that blocks the next one. */
    @AfterEach
    void closeWindows() throws Exception {
        if (app == null) {
            return;
        }
        for (Window w : Anwendung.openWindows()) {
            if (w != app.window()) {
                SwingUtilities.invokeLater(w::dispose);
            }
        }
        Bediener.settle();
        Anwendung.onEdt(() -> app.window().setEnabled(true));
        Bediener.settle();
        Bediener.activate(app.window());
    }

    void open(Path file) throws Exception {
        TimeWarnings.EnableHighPointWarning = true;
        app = Anwendung.get();
        app.open(file);
    }

    ASchwimmer schwimmer(int startnummer) throws Exception {
        AWettkampf<?> wk = app.wettkampf();
        return wk.getSchwimmer().stream().filter(s -> s.getStartnummer() == startnummer).findFirst().orElseThrow();
    }

    /** The component that follows {@code anchor} in its container, e.g. the name label after a start number field. */
    static Component next(Component anchor, int offset) throws Exception {
        return Anwendung.call(() -> {
            Container parent = anchor.getParent();
            List<Component> children = List.of(parent.getComponents());
            return children.get(children.indexOf(anchor) + offset);
        });
    }

    static String text(Component label) throws Exception {
        return Anwendung.call(() -> ((JLabel) label).getText());
    }

    static void waitForFocus(Component component) throws Exception {
        Bediener.waitUntil("focus on " + component.getClass().getSimpleName(), () -> Bediener.focusOwner() == component);
    }
}
