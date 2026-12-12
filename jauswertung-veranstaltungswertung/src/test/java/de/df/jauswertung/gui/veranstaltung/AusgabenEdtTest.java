package de.df.jauswertung.gui.veranstaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.JComponent;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.df.jauswertung.daten.veranstaltung.Veranstaltung;

class AusgabenEdtTest {

    @TempDir
    Path verzeichnis;

    private final List<String> verletzungen = new CopyOnWriteArrayList<>();
    private RepaintManager vorher;

    @BeforeEach
    void beobachten() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            vorher = RepaintManager.currentManager((JComponent) null);
            RepaintManager.setCurrentManager(new RepaintManager() {
                @Override
                public synchronized void addInvalidComponent(JComponent c) {
                    melden();
                    super.addInvalidComponent(c);
                }

                @Override
                public void addDirtyRegion(JComponent c, int x, int y, int w, int h) {
                    melden();
                    super.addDirtyRegion(c, x, y, w, h);
                }
            });
        });
    }

    @AfterEach
    void beenden() throws Exception {
        SwingUtilities.invokeAndWait(() -> RepaintManager.setCurrentManager(vorher));
    }

    private void melden() {
        if (SwingUtilities.isEventDispatchThread()) {
            return;
        }
        for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
            if (e.getClassName().startsWith("de.df.jauswertung.") && !e.getClassName().contains("AusgabenEdtTest")) {
                verletzungen.add(e.getClassName().replaceAll(".*\\.", "") + "." + e.getMethodName());
                return;
            }
        }
        verletzungen.add("jutils");
    }

    @Test
    void gesamtwertungWirdAufDemEdtAufgebaut() throws Exception {
        Veranstaltung vs = Veranstaltungsbeispiel.ersteAltersklasseOhnePunkte(verzeichnis);

        for (Veranstaltungsergebnis ergebnis : VeranstaltungsUtils.veranstaltungsergebnisse(vs, true, true)) {
            drucken(ResultsPrinter.getGesamtwertungPrintable(ergebnis));
        }

        assertEquals(List.of(), verletzungen.stream().distinct().sorted().toList());
    }

    @Test
    void siegerlisteWirdAufDemEdtAufgebaut() throws Exception {
        Veranstaltung vs = Veranstaltungsbeispiel.ersteAltersklasseOhnePunkte(verzeichnis);
        SiegerlistePrinter[] printer = new SiegerlistePrinter[1];
        SwingUtilities.invokeAndWait(() -> printer[0] = new SiegerlistePrinter(mock(Ausgabekontext.class)));

        drucken(printer[0].getPrintable(vs, VeranstaltungsUtils.veranstaltung2Wettkampf(vs, true, true), "Titel",
                new Font(Font.SANS_SERIF, Font.PLAIN, 10)));

        assertEquals(List.of(), verletzungen.stream().distinct().sorted().toList());
    }

    private static void drucken(Printable p) throws Exception {
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        PageFormat pf = new PageFormat();
        pf.setPaper(paper);
        for (int seite = 0; seite < 20; seite++) {
            Graphics2D g = new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB).createGraphics();
            int ergebnis = p.print(g, pf, seite);
            g.dispose();
            if (ergebnis != Printable.PAGE_EXISTS) {
                return;
            }
        }
    }
}
