package de.df.jauswertung.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JTable;
import javax.swing.table.TableColumn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.gui.jtable.ColumnGroup;
import de.df.jutils.gui.jtable.GroupableTableHeader;

class TableHeatUtilsKompaktTest {

    private EinzelWettkampf wk;

    @BeforeEach
    void setUp() {
        Disziplin[] zwei = { new Disziplin("A", 7000, 50, 1), new Disziplin("B", 7000, 50, 1) };
        Disziplin[] eine = { new Disziplin("C", 7000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(2, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK 0", new Disziplin[][] { zwei, zwei }, false));
        regelwerk.setAk(1, new Altersklasse("AK 1", new Disziplin[][] { eine, eine }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, 4);
        for (int x = 0; x < 3; x++) {
            wk.addSchwimmer(wk.createTeilnehmer("", "Name " + x, "Vorname", 2010, true, "Gliederung", 0, ""));
        }
        for (int x = 3; x < 5; x++) {
            wk.addSchwimmer(wk.createTeilnehmer("", "Name " + x, "Vorname", 2010, true, "Gliederung", 1, ""));
        }
        wk.getLaufliste().erzeugen(1);
    }

    @Test
    void kopfzeileZeigtDieLaufnummernJeDisziplin() {
        JTable[] tabellen = TableHeatUtils.getLaufeinteilungKompaktTabellen(wk);

        List<List<String>> kopf = new ArrayList<>();
        for (JTable tabelle : tabellen) {
            kopf.add(laufgruppen(tabelle));
        }
        assertEquals(List.of(List.of("1", "Lauf 1", "2", "Lauf 3"), List.of("1", "Lauf 2", "2", " ")), kopf);
    }

    @Test
    void kompakteTabellenSindMoeglich() {
        assertTrue(TableHeatUtils.checkLaufeinteilungKompaktTabellen(wk));
    }

    @Test
    void teilweiseBelegteLaeufeSchreibenNichtsAufSystemErr() {
        ByteArrayOutputStream fehler = new ByteArrayOutputStream();
        PrintStream vorher = System.err;
        System.setErr(new PrintStream(fehler, true, StandardCharsets.UTF_8));
        try {
            TableHeatUtils.getLaufeinteilungKompaktTabellen(wk);
        } finally {
            System.setErr(vorher);
        }

        assertEquals("", fehler.toString(StandardCharsets.UTF_8));
    }

    private static List<String> laufgruppen(JTable tabelle) {
        GroupableTableHeader header = (GroupableTableHeader) tabelle.getTableHeader();
        List<String> texte = new ArrayList<>();
        for (int x = 3; x < tabelle.getColumnCount(); x++) {
            TableColumn spalte = tabelle.getColumnModel().getColumn(x);
            for (Object gruppe : Collections.list(header.getColumnGroups(spalte))) {
                texte.add(String.valueOf(((ColumnGroup) gruppe).getHeaderValue()));
            }
        }
        return texte;
    }
}
