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
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.util.DataTableUtils;
import de.df.jauswertung.util.DataTableUtils.RegistrationDetails;
import de.df.jauswertung.util.SelectionConstructor;
import de.df.jutils.gui.jtable.ExtendedTableModel;

final class RegistrationColumns {

    private RegistrationColumns() {
    }

    static int count(boolean einzel, RegistrationDetails details) {
        return table(einzel, details, null).getColumnCount();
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
        Disziplin[] disziplinen = { new Disziplin("A", 1, 50, 1) };
        Altersklasse ak = new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false);
        Regelwerk regelwerk = new Regelwerk(1, einzel, "");
        regelwerk.setAk(0, ak);
        AWettkampf wk = einzel ? new EinzelWettkampf(regelwerk, new Strafen())
                : new MannschaftWettkampf(regelwerk, new Strafen());
        return DataTableUtils.registration(wk, null, details, selected, false, null);
    }
}
