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
import javax.swing.SwingUtilities;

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
    void panel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel = new JWarnsymbolPanel(null, () -> SYMBOL);
            panel.setSize(100, 60);
            knopf = new JButton("x");
            knopf.setBounds(20, 10, 60, 30);
            panel.add(knopf);
        });
    }

    private int pixelLinksUnterhalbDesKnopfs(Runnable vorher) throws Exception {
        int[] pixel = new int[1];
        SwingUtilities.invokeAndWait(() -> {
            vorher.run();
            BufferedImage bild = new BufferedImage(100, 60, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = bild.createGraphics();
            panel.paint(g);
            g.dispose();
            pixel[0] = bild.getRGB(17, 42);
        });
        return pixel[0];
    }

    @Test
    void warnsymbolRagtLinksUntenUeberDenKnopfHinaus() throws Exception {
        assertEquals(ROT, pixelLinksUnterhalbDesKnopfs(() -> JWarnsymbolPanel.setWarnung(knopf, true)));
    }

    @Test
    void ohneWarnungErscheintKeinSymbol() throws Exception {
        assertNotEquals(ROT, pixelLinksUnterhalbDesKnopfs(() -> {
            JWarnsymbolPanel.setWarnung(knopf, true);
            JWarnsymbolPanel.setWarnung(knopf, false);
        }));
    }

    @Test
    void deaktivierterKnopfZeigtKeinSymbol() throws Exception {
        assertNotEquals(ROT, pixelLinksUnterhalbDesKnopfs(() -> {
            JWarnsymbolPanel.setWarnung(knopf, true);
            knopf.setEnabled(false);
        }));
    }

    @Test
    void neuzeichnenEinesKnopfsLaeuftUeberDasPanel() {
        assertTrue(panel.isPaintingOrigin());
    }
}
