package de.df.jauswertung.gui.util;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.LayoutManager;
import java.util.function.Supplier;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JPanel;

import de.df.jutils.swing.icons.Icons;

/**
 * Draws the warning symbol over the lower left corner of each enabled child marked with
 * {@link #setWarnung(JComponent, boolean)}; it reaches into the gap around the child, so the layout needs one.
 */
public class JWarnsymbolPanel extends JPanel {

    private static final String WARNUNG = JWarnsymbolPanel.class.getName() + ".warnung";
    private static final String BEOBACHTET = JWarnsymbolPanel.class.getName() + ".beobachtet";

    private final Supplier<Icon> symbol;

    public JWarnsymbolPanel(LayoutManager layout) {
        this(layout, Icons::getWarningIcon);
    }

    JWarnsymbolPanel(LayoutManager layout, Supplier<Icon> symbol) {
        super(layout);
        this.symbol = symbol;
    }

    public static void setWarnung(JComponent component, boolean warnung) {
        component.putClientProperty(WARNUNG, warnung ? Boolean.TRUE : null);
        if (component.getClientProperty(BEOBACHTET) == null) {
            component.putClientProperty(BEOBACHTET, Boolean.TRUE);
            component.addPropertyChangeListener("enabled", e -> neuZeichnen(component));
        }
        neuZeichnen(component);
    }

    public static boolean hatWarnung(JComponent component) {
        return Boolean.TRUE.equals(component.getClientProperty(WARNUNG));
    }

    private static void neuZeichnen(JComponent component) {
        Container parent = component.getParent();
        (parent != null ? parent : component).repaint();
    }

    @Override
    protected boolean isPaintingOrigin() {
        return true;
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        for (Component child : getComponents()) {
            if (child instanceof JComponent c && c.isVisible() && c.isEnabled() && hatWarnung(c)) {
                Icon icon = symbol.get();
                int ueberstand = icon.getIconWidth() / 4;
                int unten = c.getY() + c.getHeight() + ueberstand;
                icon.paintIcon(this, g, c.getX() - ueberstand, unten - icon.getIconHeight());
            }
        }
    }
}
