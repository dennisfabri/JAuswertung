package de.df.jauswertung.gui.plugins.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

import javax.swing.JComponent;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.DataTableUtils;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.plugin.IPluginManager;

class DruckerEdtTest {

    private final List<String> verletzungen = new CopyOnWriteArrayList<>();
    private RepaintManager vorher;
    private EinzelWettkampf wk;
    private SessionPlugin core;

    @BeforeEach
    void setUp() throws Exception {
        Disziplin[] disziplinen = { new Disziplin("A", 7000, 50, 1), new Disziplin("B", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(2, true, FormelILS.ID);
        for (int x = 0; x < 2; x++) {
            Altersklasse ak = new Altersklasse("AK " + x, new Disziplin[][] { disziplinen, disziplinen }, false);
            ak.setEinzelwertung(true);
            regelwerk.setAk(x, ak);
        }
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, 4);
        for (int x = 0; x < 6; x++) {
            Teilnehmer t = wk.createTeilnehmer("", "Name " + x, "Vorname", 2010, x % 2 == 0, "Gliederung " + x, x % 2, "");
            t.setZeit(0, 6000 + 100 * x);
            t.setZeit(1, 6500 + 100 * x);
            wk.addSchwimmer(t);
        }
        wk.getLaufliste().erzeugen(1);

        core = mock(SessionPlugin.class);
        doReturn(wk).when(core).getWettkampf();
        doReturn(wk).when(core).getFilteredWettkampf();
        doReturn(new Date()).when(core).getLastChangedDate();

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
    void tearDown() throws Exception {
        SwingUtilities.invokeAndWait(() -> RepaintManager.setCurrentManager(vorher));
    }

    private void melden() {
        if (SwingUtilities.isEventDispatchThread()) {
            return;
        }
        for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
            if (e.getClassName().startsWith("de.df.jauswertung.") && !e.getClassName().contains("DruckerEdtTest")) {
                verletzungen.add(e.getClassName().replaceAll(".*\\.", "") + "." + e.getMethodName());
                return;
            }
        }
        verletzungen.add("jutils");
    }

    private static <T> T aufDemEdt(Supplier<T> s) throws Exception {
        Object[] ergebnis = new Object[1];
        SwingUtilities.invokeAndWait(() -> ergebnis[0] = s.get());
        @SuppressWarnings("unchecked")
        T t = (T) ergebnis[0];
        return t;
    }

    private void pruefen(Supplier<Printable> ausgabe) throws Exception {
        verletzungen.clear();
        drucken(ausgabe.get());
        assertEquals(List.of(), verletzungen.stream().distinct().sorted().toList());
    }

    @Test
    void laufeinteilungJeLauf() throws Exception {
        LaufeinteilungPrinter p = aufDemEdt(() -> new LaufeinteilungPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(0));
    }

    @Test
    void laufeinteilungJeAltersklasse() throws Exception {
        LaufeinteilungPrinter p = aufDemEdt(() -> new LaufeinteilungPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(1));
    }

    @Test
    void laufeinteilungJeGliederung() throws Exception {
        LaufeinteilungPrinter p = aufDemEdt(() -> new LaufeinteilungPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(2));
    }

    @Test
    void laufeinteilungKompakt() throws Exception {
        LaufeinteilungPrinter p = aufDemEdt(() -> new LaufeinteilungPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(3));
    }

    @Test
    void laufeinteilungKompaktTabellen() throws Exception {
        LaufeinteilungKompaktPrinter p = aufDemEdt(() -> new LaufeinteilungKompaktPrinter(mock(IPluginManager.class), core));
        pruefen(p::getPrintable);
    }

    @Test
    void startpass() throws Exception {
        StartpassPrinter p = aufDemEdt(() -> new StartpassPrinter(mock(IPluginManager.class), core));
        boolean[] alle = new boolean[DataTableUtils
                .registrationColumnSelection(ASelectionlistPrinter.DETAILS, true, ASelectionlistPrinter.VORAUSWAHL)
                .getTexts().length];
        Arrays.fill(alle, true);
        pruefen(() -> p.create(new ASelectionlistPrinter.Optionen(alle, 2)));
    }

    @Test
    void zeitlimits() throws Exception {
        BrokenLimitsPrinter p = aufDemEdt(() -> new BrokenLimitsPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(0));
    }

    @Test
    void rekorde() throws Exception {
        BrokenRecordsPrinter p = aufDemEdt(() -> new BrokenRecordsPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(0, false));
    }

    @Test
    void medaillenspiegel() throws Exception {
        MedaillenspiegelPrinter p = aufDemEdt(() -> new MedaillenspiegelPrinter(mock(IPluginManager.class), core));
        pruefen(p::getPrintable);
    }

    @Test
    void medaillenliste() throws Exception {
        ListOfMedalsPrinter p = aufDemEdt(() -> new ListOfMedalsPrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(false));
    }

    @Test
    void medaillenlisteJeDisziplin() throws Exception {
        ListOfMedalsPerDisciplinePrinter p = aufDemEdt(
                () -> new ListOfMedalsPerDisciplinePrinter(mock(IPluginManager.class), core));
        pruefen(() -> p.getPrintable(wk, false));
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
