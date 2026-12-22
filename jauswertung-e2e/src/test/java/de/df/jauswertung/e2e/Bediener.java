package de.df.jauswertung.e2e;

import static org.junit.jupiter.api.Assertions.fail;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.EventQueue;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;

/**
 * Works the application like a user: keys go through the event queue to the focus owner, buttons are clicked, and
 * modal dialogs are waited for and answered. Every input is posted, so a dialog it opens does not block the test.
 */
final class Bediener {

    private static final long TIMEOUT_MS = 10_000;

    private Bediener() {
    }

    static void focus(Component component) throws Exception {
        activate(SwingUtilities.getWindowAncestor(component));
        waitUntil("focus on " + component.getClass().getSimpleName(), () -> {
            if (focusOwner() == component) {
                return true;
            }
            component.requestFocusInWindow();
            return false;
        });
    }

    /** Makes the window the focused one, as a click into it does. */
    static void activate(Window window) throws Exception {
        waitUntil("focus on the window " + window.getClass().getSimpleName(), () -> {
            if (KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow() == window) {
                return true;
            }
            if (window.isEnabled()) {
                window.toFront();
                Component recent = window.getMostRecentFocusOwner();
                if (recent != null && recent != window) {
                    recent.requestFocus();
                } else {
                    window.requestFocus();
                }
            }
            return false;
        });
    }

    static Component focusOwner() {
        return KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
    }

    /** Types the characters one by one, each as pressed, typed and released. */
    static void type(String text) throws Exception {
        for (char c : text.toCharArray()) {
            int code = KeyEvent.getExtendedKeyCodeForChar(c);
            Component first = post(null, KeyEvent.KEY_PRESSED, code, 0, c);
            post(first, KeyEvent.KEY_TYPED, KeyEvent.VK_UNDEFINED, 0, c);
            post(first, KeyEvent.KEY_RELEASED, code, 0, c);
            settle();
        }
    }

    static void press(int keyCode) throws Exception {
        press(keyCode, 0);
    }

    static void press(int keyCode, int modifiers) throws Exception {
        char c = keyCode == KeyEvent.VK_ENTER ? '\n' : KeyEvent.CHAR_UNDEFINED;
        Component first = post(null, KeyEvent.KEY_PRESSED, keyCode, modifiers, c);
        if (c != KeyEvent.CHAR_UNDEFINED) {
            post(first, KeyEvent.KEY_TYPED, KeyEvent.VK_UNDEFINED, modifiers, c);
        }
        post(first, KeyEvent.KEY_RELEASED, keyCode, modifiers, c);
        settle();
    }

    /**
     * Posts the event to the focus owner. When the key press closed its window, nothing has the focus any more (there
     * is no window manager to activate the owner); the rest of the key then goes to where the press went.
     */
    private static Component post(Component pressed, int id, int keyCode, int modifiers, char c) throws Exception {
        if (pressed == null) {
            waitUntil("a component with the focus", () -> focusOwner() != null);
        } else {
            settle();
        }
        Component owner = Anwendung.call(Bediener::focusOwner);
        Component target = owner != null ? owner : pressed;
        AWTEvent event = new KeyEvent(target, id, System.currentTimeMillis(), modifiers, keyCode, c);
        queue().postEvent(event);
        return target;
    }

    static void click(AbstractButton button) throws Exception {
        SwingUtilities.invokeLater(button::doClick);
        settle();
    }

    static void select(JComboBox<?> box, int index) throws Exception {
        SwingUtilities.invokeLater(() -> box.setSelectedIndex(index));
        settle();
    }

    /** Waits until the events posted so far and the work they queued have run. */
    static void settle() throws Exception {
        Anwendung.flush();
    }

    /** Waits for a window (dialog or frame) that is not open yet. */
    static Window awaitWindow(Set<Window> before) throws Exception {
        Window[] found = new Window[1];
        waitUntil("a window to open", () -> {
            for (Window w : Window.getWindows()) {
                if (w.isShowing() && !before.contains(w)) {
                    found[0] = w;
                    return true;
                }
            }
            return false;
        });
        waitUntil("the window to get the focus",
                () -> KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow() == found[0]);
        awaitSteadyFocus();
        return found[0];
    }

    /**
     * A window that opens or closes moves the focus with queued requests (often {@code EDTUtils.requestFocus}); a
     * user types only after that, so the tests wait until the focus owner stays the same for a moment.
     */
    static void awaitSteadyFocus() throws Exception {
        Component last = null;
        int steady = -1;
        long end = System.currentTimeMillis() + TIMEOUT_MS;
        while (steady < 4) {
            settle();
            Component owner = Anwendung.call(Bediener::focusOwner);
            steady = steady >= 0 && owner == last ? steady + 1 : 0;
            last = owner;
            if (System.currentTimeMillis() > end) {
                fail("Timed out waiting for the focus to settle, last owner " + last);
            }
            Thread.sleep(25);
        }
    }

    /** Clicks the menu item with that text in the menu bar of the window. */
    static void menu(JFrame window, String text) throws Exception {
        JMenuItem item = Anwendung.call(() -> {
            JMenuBar bar = window.getJMenuBar();
            for (int m = 0; m < bar.getMenuCount(); m++) {
                JMenu menu = bar.getMenu(m);
                for (int i = 0; i < menu.getItemCount(); i++) {
                    JMenuItem candidate = menu.getItem(i);
                    if (candidate != null && text.equals(candidate.getText())) {
                        return candidate;
                    }
                }
            }
            return null;
        });
        if (item == null) {
            fail("No menu item " + text);
        }
        click(item);
    }

    /** Waits for a modal dialog that is not open yet. */
    static Dialog awaitDialog(Set<Window> before) throws Exception {
        Dialog[] found = new Dialog[1];
        waitUntil("a dialog to open", () -> {
            for (Window w : Window.getWindows()) {
                if (w instanceof Dialog d && d.isShowing() && !before.contains(d)) {
                    found[0] = d;
                    return true;
                }
            }
            return false;
        });
        waitUntil("the dialog to get the focus",
                () -> KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow() == found[0]);
        awaitSteadyFocus();
        return found[0];
    }

    static Set<Window> windows() {
        return Set.copyOf(Anwendung.openWindows());
    }

    /** Presses the button of the dialog with that text, e.g. "Ja" or "Nein" of a question. */
    static void answer(Window dialog, String buttonText) throws Exception {
        List<AbstractButton> buttons = Anwendung.call(() -> Anwendung.find(dialog, AbstractButton.class));
        for (AbstractButton b : buttons) {
            if (buttonText.equals(b.getText())) {
                click(b);
                waitUntil("the dialog to close", () -> !dialog.isShowing());
                returnFocus(dialog);
                return;
            }
        }
        fail("No button " + buttonText + " in " + buttons.stream().map(AbstractButton::getText)
                .collect(Collectors.joining(", ")));
    }

    /**
     * Without a window manager nobody activates the owner when a dialog closes; on a desktop the window manager does.
     */
    static void returnFocus(Window closed) throws Exception {
        Window owner = closed.getOwner();
        if (owner != null && owner.isShowing() && owner.isEnabled()) {
            activate(owner);
        }
        awaitSteadyFocus();
    }

    static String focusState() {
        KeyboardFocusManager k = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        return "focus owner " + name(k.getFocusOwner()) + ", focused window " + name(k.getFocusedWindow())
                + ", active window " + name(k.getActiveWindow()) + ", windows " + Anwendung.openWindows().stream()
                        .map(w -> name(w) + (w.isEnabled() ? "" : " (disabled)")).toList();
    }

    private static String name(Component c) {
        return c == null ? "none" : c.getClass().getSimpleName();
    }

    static void waitUntil(String what, BooleanSupplier condition) throws Exception {
        long end = System.currentTimeMillis() + TIMEOUT_MS;
        while (!Anwendung.call(condition::getAsBoolean)) {
            if (System.currentTimeMillis() > end) {
                fail("Timed out waiting for " + what + "; " + Anwendung.call(Bediener::focusState));
            }
            Thread.sleep(20);
        }
    }

    private static EventQueue queue() {
        return Toolkit.getDefaultToolkit().getSystemEventQueue();
    }
}
