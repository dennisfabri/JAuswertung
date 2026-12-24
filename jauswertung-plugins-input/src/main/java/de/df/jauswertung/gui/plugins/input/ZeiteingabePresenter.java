package de.df.jauswertung.gui.plugins.input;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.core.zeiteingabe.ZeitpruefungResult;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.SearchUtils;
import de.df.jauswertung.util.ergebnis.DataType;
import de.df.jauswertung.util.ergebnis.FormelManager;

/**
 * The time input without Swing: which swimmer a start number finds, what a row shows, how a typed time is stored and
 * when it is asked about. Times and penalties always belong to the selected discipline.
 */
final class ZeiteingabePresenter {

    private final Supplier<? extends AWettkampf<?>> wettkampf;
    private final ZeiteingabeService zeiteingabe;
    private final BiConsumer<ASchwimmer, Integer> strafeGeaendert;
    private ZeiteingabeView view;

    private ASchwimmer[] schwimmer = new ASchwimmer[0];
    private boolean[] startnummerOk = new boolean[0];
    private boolean[] disziplinOk = new boolean[0];
    private boolean[] teilnahmeOk = new boolean[0];
    private boolean[] zeitOk = new boolean[0];

    private int disziplin = 0;
    private int disziplinen = 0;
    private boolean nachZeiten = true;

    ZeiteingabePresenter(Supplier<? extends AWettkampf<?>> wettkampf, ZeiteingabeService zeiteingabe,
            BiConsumer<ASchwimmer, Integer> strafeGeaendert) {
        this.wettkampf = wettkampf;
        this.zeiteingabe = zeiteingabe;
        this.strafeGeaendert = strafeGeaendert;
    }

    void setView(ZeiteingabeView view) {
        this.view = view;
    }

    ASchwimmer getSchwimmer(int zeile) {
        return schwimmer[zeile];
    }

    int getDisziplin() {
        return disziplin;
    }

    private boolean istNachZeiten() {
        return FormelManager.getInstance().get(wettkampf.get().getRegelwerk().getFormelID()).getDataType()
                .equals(DataType.TIME);
    }

    void aendereZeilen() {
        int anzahl = view.getZeilenanzahl();
        boolean neu = istNachZeiten();
        if (anzahl == schwimmer.length && neu == nachZeiten) {
            return;
        }
        nachZeiten = neu;
        int alt = schwimmer.length;
        schwimmer = Arrays.copyOf(schwimmer, anzahl);
        startnummerOk = verlaengert(startnummerOk, anzahl);
        disziplinOk = verlaengert(disziplinOk, anzahl);
        teilnahmeOk = verlaengert(teilnahmeOk, anzahl);
        zeitOk = verlaengert(zeitOk, anzahl);
        view.zeigeZeilen(anzahl, nachZeiten);
        for (int x = alt; x < anzahl; x++) {
            zeigeZeile(x, true);
        }
    }

    private static boolean[] verlaengert(boolean[] werte, int anzahl) {
        boolean[] neu = Arrays.copyOf(werte, anzahl);
        for (int x = werte.length; x < anzahl; x++) {
            neu[x] = true;
        }
        return neu;
    }

    void aktualisiere() {
        if (istNachZeiten() != nachZeiten) {
            aendereZeilen();
        }
        AWettkampf<?> wk = wettkampf.get();
        if (wk.getSchwimmeranzahl() == 0 || wk.isHeatBased()) {
            view.setAktiv(false);
            return;
        }
        view.setAktiv(true);
        int anzahl = wk.getRegelwerk().getMaxDisciplineCount();
        if (anzahl != disziplinen) {
            disziplinen = anzahl;
            if (disziplin < 0 || disziplin >= anzahl) {
                disziplin = 0;
            }
            view.zeigeDisziplinen(anzahl, disziplin);
        }
        zeigeAlleZeilen();
    }

    void disziplinGewaehlt(int index) {
        if (index != disziplin) {
            disziplin = index;
            zeigeAlleZeilen();
        }
    }

    private void zeigeAlleZeilen() {
        for (int x = 0; x < schwimmer.length; x++) {
            zeigeZeile(x, true);
            pruefeZeit(x);
        }
    }

    void startnummerGeaendert(int zeile) {
        zeigeZeile(zeile, true);
    }

    void zeitGeaendert(int zeile) {
        pruefeZeit(zeile);
        ASchwimmer s = schwimmer[zeile];
        if (zeitOk[zeile] && s != null && s.getAK().getDiszAnzahl() > disziplin) {
            zeiteingabe.setZeit(s, disziplin, view.getZeit(zeile));
            zeigeZeile(zeile, false);
        }
    }

    private void pruefeZeit(int zeile) {
        zeitOk[zeile] = view.isZeitGueltig(zeile);
        zeigeStatus();
    }

    /** @return false if the user wants to correct the time; the input is marked for it then */
    boolean bestaetigeZeit(int zeile) {
        ASchwimmer s = schwimmer[zeile];
        if (s == null) {
            return true;
        }
        int zeit = s.getZeit(disziplin);
        if (zeiteingabe.pruefeZeit(s, disziplin, zeit) == ZeitpruefungResult.PLAUSIBEL
                || view.bestaetigeZeit(s, zeit)) {
            return true;
        }
        view.markiereZeit(zeile);
        return false;
    }

    boolean setStrafen(int zeile, List<Strafe> strafen) {
        ASchwimmer s = schwimmer[zeile];
        if (s.getStrafen(disziplin).isEmpty() && strafen.isEmpty()) {
            return false;
        }
        s.setStrafen(disziplin, strafen);
        return true;
    }

    void addStrafe(int zeile, Strafe strafe) {
        schwimmer[zeile].addStrafe(disziplin, strafe);
    }

    void entferneStrafen(int zeile) {
        ASchwimmer s = schwimmer[zeile];
        s.setStrafen(disziplin, new LinkedList<>());
        zeigeZeile(zeile, false);
        strafeGeaendert.accept(s, disziplin);
    }

    void strafeGeaendert(int zeile) {
        zeigeZeile(zeile, false);
    }

    void oeffneStrafen(int zeile) {
        view.oeffneStrafen(schwimmer[zeile], disziplin);
    }

    void oeffneStrafpunkte(int zeile) {
        view.oeffneStrafpunkte(schwimmer[zeile], disziplin);
    }

    void oeffneStrafcode(int zeile) {
        view.oeffneStrafcode(schwimmer[zeile], disziplin);
    }

    void oeffneMittelzeit(int zeile) {
        view.oeffneMittelzeit(schwimmer[zeile], disziplin);
    }

    private void zeigeZeile(int zeile, boolean mitEingabe) {
        startnummerOk[zeile] = true;
        disziplinOk[zeile] = true;
        zeitOk[zeile] = true;
        teilnahmeOk[zeile] = true;
        view.zeigeZeile(zeile, zeile(zeile), mitEingabe);
        zeigeStatus();
    }

    private ZeiteingabeEntry zeile(int zeile) {
        schwimmer[zeile] = null;
        if (!view.isStartnummerGueltig(zeile)) {
            startnummerOk[zeile] = false;
            return new ZeiteingabeEntry(I18n.get("NoNumberFormat"), false, "", "", "", 0, false, null, false);
        }
        ASchwimmer s = SearchUtils.getSchwimmer(wettkampf.get(), view.getStartnummer(zeile));
        if (s == null) {
            boolean leer = view.getStartnummerText(zeile).isEmpty();
            startnummerOk[zeile] = leer;
            return new ZeiteingabeEntry(leer ? "" : I18n.get("NotFound"), false, "", "", "", 0, false, "", false);
        }
        if (Arrays.asList(schwimmer).contains(s)) {
            startnummerOk[zeile] = false;
            return new ZeiteingabeEntry(I18n.get("AlreadyShown"), true, "", "", "", 0, false, "", false);
        }
        schwimmer[zeile] = s;
        String altersklasse = I18n.getAgeGroupAsString(s);
        if (s.getAK().getDiszAnzahl() <= disziplin) {
            disziplinOk[zeile] = false;
            return new ZeiteingabeEntry(s.getName(), false, s.getGliederung(), altersklasse, "", 0, false, "", false);
        }
        String name = s.getAK().getDisziplin(disziplin, s.isMaennlich()).getName();
        if (!s.isDisciplineChosen(disziplin)) {
            teilnahmeOk[zeile] = false;
            return new ZeiteingabeEntry(s.getName(), false, s.getGliederung(), altersklasse, name, 0, false, "", false);
        }
        String strafe = PenaltyUtils.getPenaltyShortText(s.getAkkumulierteStrafe(disziplin), s.getAK());
        return new ZeiteingabeEntry(s.getName(), false, s.getGliederung(), altersklasse, name,
                Math.max(0, s.getZeit(disziplin)), true, strafe, true);
    }

    private void zeigeStatus() {
        view.zeigeStatus(new ZeiteingabeStatus(fehlt(zeitOk), fehlt(startnummerOk), fehlt(disziplinOk),
                fehlt(teilnahmeOk)));
    }

    private static boolean fehlt(boolean[] ok) {
        for (boolean b : ok) {
            if (!b) {
                return true;
            }
        }
        return false;
    }
}
