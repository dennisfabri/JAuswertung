package de.df.jauswertung.print;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.swing.JComponent;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.regelwerk.Strafarten;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jauswertung.io.InputManager;
import de.df.jutils.print.PageMode;
import de.df.jutils.print.printables.JTablePrintable;

class DruckAusgabenEdtTest {

    private static final String EINZEL = "src/test/resources/compatibility/2026/Einzel.wk";
    private static final String MANNSCHAFT = "src/test/resources/compatibility/2026/Mannschaft.wk";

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

                @Override
                public void setDoubleBufferingEnabled(boolean enabled) {
                    melden();
                    super.setDoubleBufferingEnabled(enabled);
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
            if (e.getClassName().startsWith("de.df.jauswertung.") && !e.getClassName().contains("DruckAusgabenEdtTest")) {
                verletzungen.add(e.getClassName().replaceAll(".*\\.", "") + "." + e.getMethodName());
                return;
            }
        }
        verletzungen.add("jutils");
    }

    static Stream<Arguments> ausgaben() {
        return Stream.<Object[]> of(
                a("Protokoll Einzel", EINZEL, wk -> new ProtocolPrintable<>(wk)),
                a("Protokoll Mannschaft", MANNSCHAFT, wk -> new ProtocolPrintable<>(wk)),
                a("Ergebnisse", EINZEL, wk -> PrintUtils.getResultsPrintable(wk, false, true, false, 0)),
                a("Bestzeiten", EINZEL, PrintableCreator::createBestzeitenPrintable),
                a("Statistik", EINZEL, wk -> new StatisticsPrintable<>(wk)),
                a("Strafenkatalog", EINZEL, wk -> new PenaltyCatalogPrintable<>(wk)),
                a("Strafenliste kurz", EINZEL, wk -> PrintableCreator.createPenaltiesPrintable(wk, true)),
                a("Strafenliste lang", EINZEL, wk -> PrintableCreator.createPenaltiesPrintable(wk, false)),
                a("Zielrichterentscheide", EINZEL, PrintableCreator::createZielrichterentscheidPrintable),
                a("Kampfrichter kompakt", EINZEL, wk -> RefereesTableCompactCreator.getPrintable(wk.getKampfrichterverwaltung())),
                a("Kampfrichter sehr kompakt", EINZEL, wk -> RefereesTableVeryCompactCreator.getPrintable(wk.getKampfrichterverwaltung())),
                a("Laufübersicht", EINZEL, PrintUtils::getLaufuebersicht),
                a("Disziplinen", EINZEL, wk -> PrintManager.getPrintable(PrintUtils.getDisciplinesTable(wk.getRegelwerk()), "", JTablePrintable.OPT_ALL, true, true)),
                a("Recorder", EINZEL, wk -> new RecorderPrintable<>(wk, true, true, true, true)),
                a("Sprecherliste", EINZEL, wk -> new SprecherlistePrintable<>(wk, true, true, true, true, true, true)),
                a("Regelwerk", EINZEL, wk -> new RulebookSettingsPrintable(wk.getRegelwerk(), true)),
                a("Mannschaftsnamen", MANNSCHAFT, wk -> new TeamnamesRegistrationPrintable((MannschaftWettkampf) (AWettkampf<?>) wk, null)),
                a("Strafpunkte", EINZEL, wk -> new StrafpunktePrintable<>(wk, wk.getSchwimmer().getFirst(), 0,
                        new Strafe("Strafe", "S", Strafarten.STRAFPUNKTE, 10))),
                a("Urkunden", EINZEL, wk -> new UrkundenPrintable<>(wk, wk.getSchwimmer(), 0, false, false)),
                a("Startkarten", EINZEL, wk -> new StartkartenPrintable(wk, PageMode.FOUR_PER_PAGE, false, true, 0, 0)),
                a("Zieleinlaufkarten", EINZEL, wk -> new ZieleinlaufkartenPrintable<>(new AWettkampf[] { wk }, PageMode.FOUR_PER_PAGE, true, 0, 0)),
                a("Fehlermeldekarten", EINZEL, wk -> new FehlermeldekartenPrintable(PageMode.FOUR_PER_PAGE)))
                .map(Arguments::of);
    }

    private static Object[] a(String name, String datei, Function<AWettkampf<ASchwimmer>, Printable> ausgabe) {
        return new Object[] { name, datei, ausgabe };
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ausgaben")
    void wirdOhneSwingZugriffeAusserhalbDesEdtErstelltUndGedruckt(String name, String datei,
            Function<AWettkampf<ASchwimmer>, Printable> ausgabe) throws Exception {
        AWettkampf<ASchwimmer> wk = InputManager.ladeWettkampf(datei);

        Printable p = ausgabe.apply(wk);
        drucken(p);

        assertEquals(List.of(), verletzungen.stream().distinct().sorted().toList());
    }

    private static void drucken(Printable p) throws Exception {
        if (p == null) {
            return;
        }
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        PageFormat pf = new PageFormat();
        pf.setPaper(paper);
        for (int seite = 0; seite < 100; seite++) {
            BufferedImage bild = new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = bild.createGraphics();
            int ergebnis = p.print(g, pf, seite);
            g.dispose();
            if (ergebnis != Printable.PAGE_EXISTS) {
                return;
            }
        }
    }
}
