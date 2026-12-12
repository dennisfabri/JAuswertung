package de.df.jauswertung.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;
import javax.swing.JButton;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JWarnsymbolPanelTest {

    private static final int ROT = Color.RED.getRGB();

    private static final Icon SYMBOL = new Icon() {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(Color.RED);
            g.fillRect(x, y, 16, 16);
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    };

    private JWarnsymbolPanel panel;
    private JButton knopf;

    @BeforeEach
    void panel() {
        panel = new JWarnsymbolPanel(null, () -> SYMBOL);
        panel.setSize(100, 60);
        knopf = new JButton("x");
        knopf.setBounds(20, 10, 60, 30);
        panel.add(knopf);
    }

    private int pixelLinksUnterhalbDesKnopfs() {
        BufferedImage bild = new BufferedImage(100, 60, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bild.createGraphics();
        panel.paint(g);
        g.dispose();
        return bild.getRGB(17, 42);
    }

    @Test
    void warnsymbolRagtLinksUntenUeberDenKnopfHinaus() {
        JWarnsymbolPanel.setWarnung(knopf, true);

        assertEquals(ROT, pixelLinksUnterhalbDesKnopfs());
    }

    @Test
    void ohneWarnungErscheintKeinSymbol() {
        JWarnsymbolPanel.setWarnung(knopf, true);
        JWarnsymbolPanel.setWarnung(knopf, false);

        assertNotEquals(ROT, pixelLinksUnterhalbDesKnopfs());
    }

    @Test
    void deaktivierterKnopfZeigtKeinSymbol() {
        JWarnsymbolPanel.setWarnung(knopf, true);
        knopf.setEnabled(false);

        assertNotEquals(ROT, pixelLinksUnterhalbDesKnopfs());
    }

    @Test
    void neuzeichnenEinesKnopfsLaeuftUeberDasPanel() {
        assertTrue(panel.isPaintingOrigin());
    }
}
