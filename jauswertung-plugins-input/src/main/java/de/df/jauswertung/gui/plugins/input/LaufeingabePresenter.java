package de.df.jauswertung.gui.plugins.input;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LAUF_LIST_CHANGED;
import static de.df.jauswertung.daten.PropertyConstants.HEATS_LANES;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.core.zeiteingabe.ZeitpruefungResult;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.laufliste.HeatsNumberingScheme;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.laufliste.Laufliste;
import de.df.jauswertung.daten.laufliste.OWDisziplin;
import de.df.jauswertung.daten.laufliste.OWLauf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.ergebnis.DataType;
import de.df.jauswertung.util.ergebnis.FormelManager;
import de.df.jauswertung.util.format.StartnumberFormatManager;
import de.df.jauswertung.util.vergleicher.SchwimmerStartnummernVergleicher;
import de.df.jutils.util.StringTools;

/**
 * The heat input without Swing: which heats are offered, what each lane shows, how a typed time is stored and when it
 * is asked about. Without heats per round the time belongs to the discipline of the lane, with them to the round.
 */
final class LaufeingabePresenter {

    private final Supplier<? extends AWettkampf<?>> wettkampf;
    private final ZeiteingabeService zeiteingabe;
    private final BooleanSupplier zielrichterentscheidMoeglich;
    private LaufeingabeView view;

    private LauflisteStrategy strategy;
    private int bahnen = -1;
    private boolean nachZeiten = true;
    private ASchwimmer[] schwimmer = new ASchwimmer[0];
    private boolean zeigtBahnen = false;

    LaufeingabePresenter(Supplier<? extends AWettkampf<?>> wettkampf, ZeiteingabeService zeiteingabe,
            BooleanSupplier zielrichterentscheidMoeglich) {
        this.wettkampf = wettkampf;
        this.zeiteingabe = zeiteingabe;
        this.zielrichterentscheidMoeglich = zielrichterentscheidMoeglich;
    }

    void setView(LaufeingabeView view) {
        this.view = view;
    }

    ASchwimmer getSchwimmer(int bahn) {
        return schwimmer[bahn];
    }

    int getDisziplin(int bahn) {
        return strategy.getDisziplin(bahn);
    }

    boolean isNachZeiten() {
        return nachZeiten;
    }

    void aktualisiere(long grund) {
        AWettkampf<?> wk = wettkampf.get();
        if (wk.isHeatBased()) {
            if (wk.getLauflisteOW().isEmpty()) {
                view.setAktiv(false);
                return;
            }
        } else {
            Laufliste<?> laufliste = wk.getLaufliste();
            if ((laufliste.getLaufliste() == null) || (laufliste.getLaufliste().isEmpty())) {
                view.setAktiv(false);
            }
        }
        aktualisiereBahnen((grund & REASON_LAUF_LIST_CHANGED) > 0);
    }

    private void aktualisiereBahnen(boolean laufListeGeaendert) {
        strategy = wettkampf.get().isHeatBased() ? new RundenbasierteLauflisteStrategy()
                : new DirekteLauflisteStrategy();
        strategy.init();

        boolean leer = strategy.isEmpty();
        view.setAktiv(!leer);
        if (leer) {
            return;
        }

        boolean nachZeitenNeu = FormelManager.getInstance().get(wettkampf.get().getRegelwerk().getFormelID())
                .getDataType().equals(DataType.TIME);
        int anzahl = strategy.getBahnen();
        if (bahnen != anzahl || nachZeitenNeu != nachZeiten) {
            bahnen = anzahl;
            nachZeiten = nachZeitenNeu;
            schwimmer = new ASchwimmer[bahnen];
            view.zeigeBahnen(bahnen, nachZeiten, strategy.getSortierung());
        }

        if (laufListeGeaendert) {
            strategy.laufListeGeaendert();
        }
        zeigeBahnen();
    }

    private int gewaehlterLauf() {
        return Math.max(view.getLauf(), 0);
    }

    private void zeigeBahnen() {
        if (zeigtBahnen) {
            return;
        }
        try {
            zeigtBahnen = true;
            strategy.zeigeBahnen(gewaehlterLauf());
        } finally {
            zeigtBahnen = false;
        }
    }

    void laufGewaehlt(int lauf) {
        strategy.laufGewaehlt(lauf);
    }

    void zeitGeaendert(int bahn) {
        if (zeigtBahnen) {
            return;
        }
        strategy.speichereZeit(view.getLauf(), bahn);
    }

    void strafeGeaendert(int bahn) {
        strategy.zeigeStrafe(gewaehlterLauf(), bahn);
    }

    /** @return false if the user wants to correct the time; the input is marked for it then */
    boolean bestaetigeZeit(int bahn) {
        ASchwimmer s = schwimmer[bahn];
        if (s == null) {
            return true;
        }
        int disziplin = strategy.getDisziplin(bahn);
        int zeit = s.getZeit(disziplin);
        if (zeiteingabe.pruefeZeit(s, disziplin, zeit) == ZeitpruefungResult.PLAUSIBEL
                || view.bestaetigeZeit(s, zeit)) {
            return true;
        }
        view.markiereZeit(bahn);
        return false;
    }

    boolean setStrafen(int bahn, List<Strafe> strafen) {
        return strategy.setStrafen(view.getLauf(), bahn, strafen);
    }

    void addStrafe(int bahn, Strafe strafe) {
        strategy.addStrafe(view.getLauf(), bahn, strafe);
    }

    void oeffneStrafen(int bahn) {
        strategy.oeffneStrafen(view.getLauf(), bahn);
    }

    void oeffneStrafpunkte(int bahn) {
        strategy.oeffneStrafpunkte(view.getLauf(), bahn);
    }

    void oeffneStrafcode(int bahn) {
        strategy.oeffneStrafcode(view.getLauf(), bahn);
    }

    void oeffneMittelzeit(int bahn) {
        strategy.oeffneMittelzeit(bahn);
    }

    void zeigeZieleinlauf() {
        strategy.zeigeZieleinlauf();
    }

    private static String gliederung(ASchwimmer s) {
        String q = s.getQualifikationsebene();
        if (!q.isEmpty()) {
            q = " (" + q + ")";
        }
        return s.getGliederung() + q;
    }

    private static String strafe(ASchwimmer s, Strafe strafe) {
        return PenaltyUtils.getPenaltyShortText(strafe, s.getAK());
    }

    private interface LauflisteStrategy {
        void init();

        boolean isEmpty();

        int getBahnen();

        String getSortierung();

        void laufListeGeaendert();

        void laufGewaehlt(int lauf);

        void zeigeBahnen(int lauf);

        void zeigeStrafe(int lauf, int bahn);

        void speichereZeit(int lauf, int bahn);

        int getDisziplin(int bahn);

        boolean setStrafen(int lauf, int bahn, List<Strafe> strafen);

        void addStrafe(int lauf, int bahn, Strafe strafe);

        void oeffneStrafen(int lauf, int bahn);

        void oeffneStrafpunkte(int lauf, int bahn);

        void oeffneStrafcode(int lauf, int bahn);

        void oeffneMittelzeit(int bahn);

        void zeigeZieleinlauf();
    }

    /** Heats of the heat list; each lane swims its own discipline. */
    private final class DirekteLauflisteStrategy implements LauflisteStrategy {

        private int[] disziplinen = new int[0];

        private Laufliste<?> laufliste() {
            return wettkampf.get().getLaufliste();
        }

        private Lauf<?> lauf(int index) {
            return laufliste().getLaufliste().get(index);
        }

        @Override
        public void init() {
        }

        @Override
        public boolean isEmpty() {
            return laufliste().isEmpty();
        }

        @Override
        public int getBahnen() {
            return wettkampf.get().getIntegerProperty(HEATS_LANES);
        }

        @Override
        public String getSortierung() {
            return I18n.get("Lane");
        }

        @Override
        public void laufListeGeaendert() {
            disziplinen = Arrays.copyOf(disziplinen, getBahnen());
            HeatsNumberingScheme scheme = wettkampf.get().getHeatsNumberingScheme();
            List<String> namen = laufliste().getLaufliste().stream().map(l -> l.getName(scheme)).toList();
            int gewaehlt = namen.isEmpty() ? -1 : Math.min(Math.max(view.getLauf(), 0), namen.size() - 1);
            view.zeigeLaeufe(namen, gewaehlt);
        }

        @Override
        public void laufGewaehlt(int index) {
            if (index >= 0) {
                Lauf<?> lauf = lauf(index);
                view.zeigeLauf(lauf.getDisziplin(), lauf.getAltersklasse(false));
            }
            view.zeigeBlaettern(index > 0, index + 1 < view.getLaufanzahl());
            zeigeBahnen(index);
        }

        @Override
        public void zeigeBahnen(int index) {
            if (index < 0) {
                return;
            }
            if (disziplinen.length != getBahnen()) {
                disziplinen = Arrays.copyOf(disziplinen, getBahnen());
            }
            Lauf<?> lauf = lauf(index);
            zeigeAktionen(lauf);
            for (int x = 0; x < lauf.getBahnen(); x++) {
                schwimmer[x] = lauf.getSchwimmer(x);
                disziplinen[x] = lauf.getDisznummer(x);
                ASchwimmer s = schwimmer[x];
                if (s == null) {
                    view.zeigeBahn(x, BahnEntry.leer(false));
                } else {
                    int d = disziplinen[x];
                    view.zeigeBahn(x, new BahnEntry(s.getName(), gliederung(s),
                            s.getAK().toString() + " " + I18n.geschlechtToString(s),
                            StartnumberFormatManager.format(s), s.getZeit(d), true,
                            strafe(s, s.getAkkumulierteStrafe(d)), isZeitlimitUeberschritten(x)));
                }
            }
        }

        private void zeigeAktionen(Lauf<?> lauf) {
            view.zeigeAktionen(lauf.alleZeitenEingegeben(), zielrichterentscheidMoeglich.getAsBoolean());
        }

        @Override
        public void zeigeStrafe(int index, int bahn) {
            Lauf<?> lauf = lauf(index);
            schwimmer[bahn] = lauf.getSchwimmer(bahn);
            disziplinen[bahn] = lauf.getDisznummer(bahn);
            ASchwimmer s = schwimmer[bahn];
            view.zeigeStrafe(bahn, s == null ? "" : strafe(s, s.getAkkumulierteStrafe(disziplinen[bahn])));
            zeigeAktionen(lauf);
        }

        @Override
        public void speichereZeit(int index, int bahn) {
            zeiteingabe.setZeit(schwimmer[bahn], disziplinen[bahn], view.getZeit(bahn));
            if (nachZeiten) {
                view.zeigeZeitlimit(bahn, isZeitlimitUeberschritten(bahn));
            }
        }

        private boolean isZeitlimitUeberschritten(int bahn) {
            ASchwimmer s = schwimmer[bahn];
            if (s == null) {
                return false;
            }
            int d = getDisziplin(bahn);
            int zeit = s.getZeit(d);
            if (zeit <= 0) {
                return false;
            }
            String disziplin = s.getAK().getDisziplin(d, s.isMaennlich()).getName();
            return s.getWettkampf().getTimelimits().isBrokenBy(zeit, s.getAkkumulierteStrafe(d), disziplin, s,
                    wettkampf.get().getIntegerProperty(PropertyConstants.YEAR_OF_COMPETITION), 0);
        }

        @Override
        public int getDisziplin(int bahn) {
            return disziplinen[bahn];
        }

        @Override
        public boolean setStrafen(int index, int bahn, List<Strafe> strafen) {
            if (schwimmer[bahn].getStrafen(disziplinen[bahn]).isEmpty() && strafen.isEmpty()) {
                return false;
            }
            schwimmer[bahn].setStrafen(disziplinen[bahn], strafen);
            return true;
        }

        @Override
        public void addStrafe(int index, int bahn, Strafe strafe) {
            schwimmer[bahn].addStrafe(disziplinen[bahn], strafe);
        }

        @Override
        public void oeffneStrafen(int index, int bahn) {
            view.oeffneStrafen(schwimmer[bahn], disziplinen[bahn]);
        }

        @Override
        public void oeffneStrafpunkte(int index, int bahn) {
            view.oeffneStrafpunkte(schwimmer[bahn], disziplinen[bahn]);
        }

        @Override
        public void oeffneStrafcode(int index, int bahn) {
            view.oeffneStrafcode(schwimmer[bahn], disziplinen[bahn]);
        }

        @Override
        public void oeffneMittelzeit(int bahn) {
            view.oeffneMittelzeit(schwimmer[bahn], getDisziplin(bahn), bahn);
        }

        @Override
        public void zeigeZieleinlauf() {
            Lauf<?> lauf = lauf(view.getLauf());
            if (!lauf.alleZeitenEingegeben()) {
                view.meldeFehlendeZeiten();
                return;
            }
            view.oeffneZieleinlauf(lauf);
        }
    }

    /** Heats of the rounds; the time belongs to the round. */
    private final class RundenbasierteLauflisteStrategy implements LauflisteStrategy {

        private record LaufEntry(String name, OWDisziplin<?> runde, OWLauf<?> lauf) {
        }

        private List<LaufEntry> laufEntries = List.of();

        @Override
        public void init() {
            laufListeGeaendert();
        }

        @Override
        public boolean isEmpty() {
            return wettkampf.get().getLauflisteOW().isEmpty();
        }

        @Override
        public int getBahnen() {
            int index = view.getLauf();
            if (index < 0 || index >= laufEntries.size()) {
                return 0;
            }
            OWDisziplin<?> d = laufEntries.get(index).runde();
            return d == null ? 0 : d.getBahnen();
        }

        @Override
        public String getSortierung() {
            return wettkampf.get().isOpenWater() ? I18n.get("NumberShort") : I18n.get("Lane");
        }

        @Override
        public void laufListeGeaendert() {
            AWettkampf<?> wk = wettkampf.get();
            Regelwerk regelwerk = wk.getRegelwerk();
            OWDisziplin<?>[] runden = wk.getLauflisteOW().getDisziplinen();
            Arrays.sort(runden, Comparator.<OWDisziplin<?>> comparingInt(regelwerk::getRundenId)
                    .thenComparingInt(d -> d.akNummer).thenComparingInt(d -> d.maennlich ? 1 : 0)
                    .thenComparingInt(d -> d.disziplin).thenComparingInt(d -> d.round));

            List<LaufEntry> neu = new ArrayList<>();
            for (OWDisziplin<?> d : runden) {
                int rundenId = regelwerk.getRundenId(d);
                for (OWLauf<?> l : d.getLaeufe()) {
                    String lauf = String.format("%03d-%02d%s", rundenId, l.getLaufnummer(),
                            StringTools.characterString(l.getLaufbuchstabe()));
                    neu.add(new LaufEntry(
                            String.format("%s - %s", lauf, I18n.getDisciplineFullName(wk, l.getDisciplineId())), d, l));
                }
            }
            laufEntries = neu;

            int index = view.getLauf();
            int gewaehlt = -1;
            if (!neu.isEmpty()) {
                index = Math.min(index, neu.size() - 1);
                gewaehlt = index != -1 ? index : 0;
            }
            view.zeigeLaeufe(neu.stream().map(LaufEntry::name).toList(), gewaehlt);
        }

        @Override
        public void laufGewaehlt(int index) {
            if (index >= 0) {
                OWDisziplin<?> d = laufEntries.get(index).runde();
                Altersklasse ak = wettkampf.get().getRegelwerk().getAk(d.akNummer);
                view.zeigeLauf(ak.getDisziplin(d.disziplin, d.maennlich).getName(),
                        I18n.getAgeGroupAsString(wettkampf.get().getRegelwerk(), ak, d.maennlich));
            }
            view.zeigeBlaettern(index > 0, index + 1 < view.getLaufanzahl());
            aktualisiereBahnen(false);
            zeigeBahnen(index);
        }

        @Override
        public void zeigeBahnen(int index) {
            if (index < 0) {
                return;
            }
            OWLauf<?> lauf = laufEntries.get(index).lauf();
            String runde = laufEntries.get(index).runde().getId();

            ASchwimmer[] werte;
            if (wettkampf.get().isOpenWater()) {
                List<ASchwimmer> alle = new ArrayList<>(lauf.getAllSchwimmer());
                alle.sort(new SchwimmerStartnummernVergleicher<>());
                werte = alle.toArray(new ASchwimmer[0]);
            } else {
                werte = new ASchwimmer[lauf.getBahnen()];
                for (int x = 0; x < werte.length; x++) {
                    werte[x] = lauf.getSchwimmer(x);
                }
            }

            zeigeAktionen(lauf);
            for (int x = 0; x < lauf.getBahnen(); x++) {
                schwimmer[x] = x < werte.length ? werte[x] : null;
                ASchwimmer s = schwimmer[x];
                if (s == null) {
                    view.zeigeBahn(x, BahnEntry.leer(null));
                } else {
                    view.zeigeBahn(x, new BahnEntry(s.getName(), gliederung(s), I18n.getAgeGroupAsString(s),
                            StartnumberFormatManager.format(s), s.getZeit(runde), true,
                            strafe(s, s.getAkkumulierteStrafe(runde)), isZeitlimitUeberschritten(index, x)));
                }
            }
        }

        private void zeigeAktionen(OWLauf<?> lauf) {
            view.zeigeAktionen(lauf.alleZeitenEingegeben(), false);
        }

        @Override
        public void zeigeStrafe(int index, int bahn) {
            LaufEntry info = laufEntries.get(index);
            ASchwimmer s = schwimmer[bahn];
            view.zeigeStrafe(bahn, s == null ? "" : strafe(s, s.getAkkumulierteStrafe(info.runde().getId())));
            zeigeAktionen(info.lauf());
        }

        @Override
        public void speichereZeit(int index, int bahn) {
            zeiteingabe.setZeit(schwimmer[bahn], laufEntries.get(index).runde(), view.getZeit(bahn));
            if (nachZeiten) {
                view.zeigeZeitlimit(bahn, isZeitlimitUeberschritten(index, bahn));
            }
        }

        private boolean isZeitlimitUeberschritten(int index, int bahn) {
            OWDisziplin<?> d = laufEntries.get(index).runde();
            ASchwimmer s = schwimmer[bahn];
            if (s == null) {
                return false;
            }
            int zeit = s.getZeit(d.getId());
            if (zeit <= 0) {
                return false;
            }
            String disziplin = s.getAK().getDisziplin(d.disziplin, s.isMaennlich()).getName();
            return s.getWettkampf().getTimelimits().isBrokenBy(zeit, s.getAkkumulierteStrafe(d.getId()), disziplin,
                    s, wettkampf.get().getIntegerProperty(PropertyConstants.YEAR_OF_COMPETITION), d.round);
        }

        @Override
        public int getDisziplin(int bahn) {
            return laufEntries.get(view.getLauf()).runde().disziplin;
        }

        @Override
        public boolean setStrafen(int index, int bahn, List<Strafe> strafen) {
            var eingabe = schwimmer[bahn].getEingabe(laufEntries.get(index).runde().getId(), true);
            if (eingabe.getStrafen().isEmpty() && strafen.isEmpty()) {
                return false;
            }
            eingabe.setStrafen(strafen);
            return true;
        }

        @Override
        public void addStrafe(int index, int bahn, Strafe strafe) {
            schwimmer[bahn].getEingabe(laufEntries.get(index).runde().getId(), true).addStrafe(strafe);
        }

        @Override
        public void oeffneStrafen(int index, int bahn) {
            view.oeffneStrafen(schwimmer[bahn], laufEntries.get(index).runde().getId());
            view.fokussiere(bahn);
        }

        @Override
        public void oeffneStrafpunkte(int index, int bahn) {
            view.oeffneStrafpunkte(schwimmer[bahn], laufEntries.get(index).runde().getId());
            view.fokussiere(bahn);
        }

        @Override
        public void oeffneStrafcode(int index, int bahn) {
            view.oeffneStrafcode(schwimmer[bahn], laufEntries.get(index).runde().getId());
            view.fokussiere(bahn);
        }

        @Override
        public void oeffneMittelzeit(int bahn) {
            // The mean time editor only knows disciplines (docs/issues/heat-input-mean-time-finals.md).
        }

        @Override
        public void zeigeZieleinlauf() {
            OWLauf<?> lauf = laufEntries.get(view.getLauf()).lauf();
            if (!lauf.alleZeitenEingegeben()) {
                view.meldeFehlendeZeiten();
                return;
            }
            view.oeffneZieleinlauf(lauf);
        }
    }
}
