package de.df.jauswertung.e2e;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_EVERYTHING_CHANGED;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.JAuswertungReasonChecker;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.DefaultInit;
import de.df.jauswertung.gui.util.IconManager;
import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.IPlugin;
import de.df.jutils.plugin.JPFrame;
import de.df.jutils.plugin.PluginManager;
import de.df.jutils.plugin.RemoteAction;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.util.TimeMeasurement;

/**
 * The whole application, started once per test run like {@code PluginApplicationLauncher} does, but without splash
 * window, start-up tip and window state. All plugins come from the real descriptors in the working directory.
 */
final class Anwendung {

    private static Anwendung instance;

    private PluginManager manager;

    private Anwendung() throws Exception {
        DefaultInit.init();
        UpdateEvent.installReasonChecker(new JAuswertungReasonChecker());
        onEdt(() -> manager = new PluginManager("JAuswertung", IconManager.getTitleImages(),
                new TimeMeasurement(null, 5), null, false, false, "plugins"));
        onEdt(() -> {
            manager.sendDataUpdateEvent("Init", REASON_EVERYTHING_CHANGED, null);
            manager.start(new RemoteAction[0]);
        });
        flush();
    }

    static synchronized Anwendung get() throws Exception {
        if (instance == null) {
            instance = new Anwendung();
        }
        return instance;
    }

    /**
     * Opens the file through the remote action "open", as a double click on a file does. Unsaved changes of the
     * previous test are dropped without asking.
     */
    void open(Path file) throws Exception {
        onEdt(() -> {
            manager.setChanged(false);
            manager.sendRemoteAction(new RemoteAction("open", file.toString()));
        });
        flush();
    }

    /** Set by every update event except loading a competition, and shown in the title of the main window. */
    boolean changed() throws Exception {
        java.lang.reflect.Field field = manager.getClass().getDeclaredField("changed");
        field.setAccessible(true);
        return call(() -> {
            try {
                return field.getBoolean(manager);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    void showPanel(String name) throws Exception {
        onEdt(() -> manager.showPanel(name));
        flush();
    }

    JPFrame window() {
        return manager.getWindow();
    }

    /**
     * The panel of a plugin as the main window shows it.
     */
    JPanel panel(String pluginId) throws Exception {
        return call(() -> ((IPlugin) feature(pluginId)).getPanelInfos()[0].getPanel());
    }

    @SuppressWarnings("unchecked")
    <T extends AWettkampf<?>> T wettkampf() throws Exception {
        return call(() -> (T) ((SessionPlugin) feature("de.df.jauswertung.core")).getWettkampf());
    }

    /**
     * The plugin manager only hands out features to plugins that declare a dependency; the tests read its table.
     */
    @SuppressWarnings("unchecked")
    IFeature feature(String id) {
        try {
            Field field = PluginManager.class.getDeclaredField("features");
            field.setAccessible(true);
            IFeature feature = ((Map<String, IFeature>) field.get(manager)).get(id);
            if (feature == null) {
                throw new IllegalArgumentException("No plugin " + id);
            }
            return feature;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static <T extends Component> List<T> find(Container container, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Component c : container.getComponents()) {
            if (type.isInstance(c)) {
                result.add(type.cast(c));
            }
            if (c instanceof Container inner) {
                result.addAll(find(inner, type));
            }
        }
        return result;
    }

    static List<Window> openWindows() {
        List<Window> result = new ArrayList<>();
        for (Window w : Window.getWindows()) {
            if (w.isShowing()) {
                result.add(w);
            }
        }
        return result;
    }

    static void onEdt(Runnable action) throws InterruptedException, InvocationTargetException {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeAndWait(action);
        }
    }

    static <T> T call(Supplier<T> action) throws InterruptedException, InvocationTargetException {
        AtomicReference<T> result = new AtomicReference<>();
        onEdt(() -> result.set(action.get()));
        return result.get();
    }

    /**
     * Lets the work run that the last action queued on the EDT, including work queued by that work.
     */
    static void flush() throws InterruptedException, InvocationTargetException {
        for (int i = 0; i < 5; i++) {
            SwingUtilities.invokeAndWait(() -> {
            });
        }
    }
}
