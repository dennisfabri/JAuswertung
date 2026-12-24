package de.df.jauswertung.gui.plugins.check;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.format.StartnumberFormatManager;
import de.df.jauswertung.util.valueobjects.TimeStatus;
import de.df.jutils.util.StringTools;

/**
 * The check list of times without Swing: which rows are shown, how an entered time is taken and when it is asked
 * about. The rows stay as they are until {@link #aktualisiereDaten()} or {@link #pruefe(ASchwimmer)}.
 */
final class ZeitenPrueflistePresenter {

    private final ZeitartStrategy art;
    private final ZeitenPruefliste pruefliste;
    private final Supplier<? extends AWettkampf<?>> wettkampf;
    private final Consumer<ASchwimmer> nachBearbeitung;
    private ZeitenPrueflisteView view;

    private List<List<StatusDetail>> eintraege = List.of();
    private boolean changed = false;

    ZeitenPrueflistePresenter(ZeitartStrategy art, Supplier<? extends AWettkampf<?>> wettkampf,
            Consumer<ASchwimmer> nachBearbeitung) {
        this.art = art;
        this.pruefliste = new ZeitenPruefliste(art);
        this.wettkampf = wettkampf;
        this.nachBearbeitung = nachBearbeitung;
    }

    void setView(ZeitenPrueflisteView view) {
        this.view = view;
    }

    void aktualisiereDaten() {
        pruefliste.baue(wettkampf.get());
        uebernehmeEintraege();
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    void pruefe(ASchwimmer s) {
        pruefliste.pruefe((AWettkampf) wettkampf.get(), s);
        uebernehmeEintraege();
    }

    private void uebernehmeEintraege() {
        List<List<StatusDetail>> neu = new ArrayList<>();
        for (int x = 0; x < pruefliste.getDisziplinen(); x++) {
            neu.add(List.copyOf(pruefliste.getEintraege(x)));
        }
        eintraege = neu;
    }

    void zeige() {
        List<List<ZeitenPrueflisteEntry>> zeilen = new ArrayList<>();
        for (int x = 0; x < eintraege.size(); x++) {
            List<ZeitenPrueflisteEntry> disziplin = new ArrayList<>();
            for (StatusDetail eintrag : eintraege.get(x)) {
                disziplin.add(zeile(eintrag, x));
            }
            zeilen.add(disziplin);
        }
        view.zeige(wettkampf.get().getRegelwerk().getMaxDisciplineCount(), zeilen, art.hatStrafen());
    }

    private ZeitenPrueflisteEntry zeile(StatusDetail eintrag, int x) {
        ASchwimmer s = eintrag.schwimmer();
        String startnummer = StartnumberFormatManager.format(s);
        String altersklasse = I18n.getAgeGroupAsString(s);
        if (s.getAK().getDiszAnzahl() <= x) {
            return new ZeitenPrueflisteEntry(startnummer, s.getName(), s.getGliederung(), altersklasse, false, "",
                    TimeStatus.NORMAL, 0, "", "");
        }
        Disziplin disziplin = s.getAK().getDisziplin(x, s.isMaennlich());
        return new ZeitenPrueflisteEntry(startnummer, s.getName(), s.getGliederung(), altersklasse, true,
                disziplin.getName(), eintrag.status(), art.getZeit(s, x), strafe(s, x),
                StringTools.zeitString(disziplin.getRec()));
    }

    private static String strafe(ASchwimmer s, int disziplin) {
        return PenaltyUtils.getPenaltyShortText(s.getAkkumulierteStrafe(disziplin), s.getAK());
    }

    void zeigeStrafen() {
        if (!art.hatStrafen()) {
            return;
        }
        for (int x = 0; x < eintraege.size(); x++) {
            for (int y = 0; y < eintraege.get(x).size(); y++) {
                view.zeigeStrafe(x, y, strafe(schwimmer(x, y), x));
            }
        }
    }

    void zeitEingegeben(int disziplin, int index, int zeit) {
        art.setZeit(schwimmer(disziplin, index), disziplin, zeit);
        changed = true;
    }

    void zeitVerlassen(int disziplin, int index) {
        ASchwimmer s = schwimmer(disziplin, index);
        if (!art.istPlausibel(s, disziplin) && !view.bestaetigeZeit(s, s.getZeit(disziplin))) {
            view.markiereZeit(disziplin, index);
        }
    }

    void bearbeite(int disziplin, int index) {
        ASchwimmer s = schwimmer(disziplin, index);
        view.bearbeite(s);
        nachBearbeitung.accept(s);
    }

    void vergebeStrafe(int disziplin, int index) {
        view.vergebeStrafe(schwimmer(disziplin, index), disziplin);
    }

    boolean hasChanged() {
        return changed;
    }

    void unsetChanged() {
        changed = false;
    }

    private ASchwimmer schwimmer(int disziplin, int index) {
        return eintraege.get(disziplin).get(index).schwimmer();
    }
}
