package de.df.jauswertung.gui.plugins.print;

import java.awt.Component;
import java.awt.Container;

import javax.swing.JButton;

import de.df.jauswertung.gui.util.I18n;

final class Buttons {

    private Buttons() {
    }

    static JButton button(Printer printer, String key) {
        JButton button = find(printer.getPanel(), I18n.get(key));
        if (button == null) {
            throw new AssertionError("No button " + key);
        }
        return button;
    }

    static JButton find(Container container, String text) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton b && text.equals(b.getText())) {
                return b;
            }
            if (c instanceof Container inner) {
                JButton b = find(inner, text);
                if (b != null) {
                    return b;
                }
            }
        }
        return null;
    }
}
