package de.df.jauswertung.gui.plugins.print;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.util.DataTableUtils;
import de.df.jauswertung.gui.util.DataTableUtils.RegistrationDetails;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.SelectionConstructor;
import de.df.jutils.gui.jtable.ExtendedTableModel;

final class RegistrationColumns {

    private RegistrationColumns() {
    }

    private static final String DISZIPLIN = "A";

    static int selectableCount(boolean einzel, RegistrationDetails details) {
        ExtendedTableModel tm = table(einzel, details, null);
        String disziplinspalte = I18n.getDisziplinShort(DISZIPLIN);
        int count = 0;
        for (int x = 0; x < tm.getColumnCount(); x++) {
            if (!disziplinspalte.equals(tm.getColumnName(x))) {
                count++;
            }
        }
        return count;
    }

    static List<String> preselected(SelectionConstructor sc) {
        List<String> result = new ArrayList<>();
        for (int x = 0; x < sc.getTexts().length; x++) {
            if (sc.getValues()[x]) {
                result.add(sc.getTexts()[x]);
            }
        }
        return result;
    }

    static List<String> texts(String... keys) {
        return Arrays.stream(keys).map(I18n::get).toList();
    }

    static List<String> titlesWithout(boolean einzel, RegistrationDetails details, SelectionConstructor sc,
            String key) {
        boolean[] selected = new boolean[sc.getTexts().length];
        Arrays.fill(selected, true);
        selected[Arrays.asList(sc.getTexts()).indexOf(I18n.get(key))] = false;

        ExtendedTableModel tm = table(einzel, details, selected);
        List<String> titles = new ArrayList<>();
        for (int x = 0; x < tm.getColumnCount(); x++) {
            titles.add(tm.getColumnName(x));
        }
        return titles;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static ExtendedTableModel table(boolean einzel, RegistrationDetails details, boolean[] selected) {
        Disziplin[] disziplinen = { new Disziplin(DISZIPLIN, 1, 50, 1) };
        Altersklasse ak = new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
        Regelwerk regelwerk = new Regelwerk(1, einzel, "");
        regelwerk.setAk(0, ak);
        AWettkampf wk;
        if (einzel) {
            EinzelWettkampf ewk = new EinzelWettkampf(regelwerk, new Strafen());
            ewk.addSchwimmer(ewk.createTeilnehmer("", "Nachname", "Vorname", 2000, false, "Gliederung", 0, ""));
            wk = ewk;
        } else {
            MannschaftWettkampf mwk = new MannschaftWettkampf(regelwerk, new Strafen());
            mwk.addSchwimmer(mwk.createMannschaft("Mannschaft", false, "Gliederung", 0, ""));
            wk = mwk;
        }
        return DataTableUtils.registration(wk, null, details, selected, false, null);
    }
}
