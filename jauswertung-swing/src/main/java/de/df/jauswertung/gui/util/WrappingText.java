package de.df.jauswertung.gui.util;

import javax.swing.JTextArea;

public final class WrappingText {

    private WrappingText() {
    }

    /**
     * Creates a read-only text that wraps at word boundaries and asks for the width of the given number of columns.
     */
    public static JTextArea create(String text, int columns) {
        JTextArea area = new JTextArea(text, 0, columns);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        // Without a width the text reports the height of its unwrapped lines, so the first pack() would cut it off.
        area.setSize(area.getPreferredSize().width, Short.MAX_VALUE);
        return area;
    }
}
