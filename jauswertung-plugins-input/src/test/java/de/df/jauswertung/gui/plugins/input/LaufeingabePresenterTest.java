package de.df.jauswertung.gui.plugins.input;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LAUF_LIST_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.core.zeiteingabe.ZeitpruefungResult;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.laufliste.OWDisziplin;
import de.df.jauswertung.daten.laufliste.OWLauf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jauswertung.util.ergebnis.FormelILSOutdoor;
import de.df.jauswertung.util.format.StartnumberFormatManager;

class LaufeingabePresenterTest {

    private static final int REC = 6000;
    private static final int BAHNEN = 4;

    private final ZeiteingabeService zeiteingabe = mock(ZeiteingabeService.class);
    private final AufzeichnendeView view = new AufzeichnendeView();
    private boolean zielrichterentscheidMoeglich = false;
    private EinzelWettkampf wk;
    private Teilnehmer max;
    private Teilnehmer kim;
    private Lauf<Teilnehmer> erster;
    private OWDisziplin<Teilnehmer> runde;
    private LaufeingabePresenter presenter;

    private void wettkampf(String formel) {
        Disziplin[] zwei = { new Disziplin("Kraul", REC, 50, 1), new Disziplin("Brust", REC, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, formel);
        regelwerk.setAk(0, new Altersklasse("AK 12", new Disziplin[][] { zwei, zwei }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, BAHNEN);
        max = wk.createTeilnehmer("", "Muster", "Max", 2010, true, "DLRG Nord", 0, "");
        wk.addSchwimmer(max);
        kim = wk.createTeilnehmer("", "Kurz", "Kim", 2010, true, "DLRG Süd", 0, "");
        wk.addSchwimmer(kim);
        when(zeiteingabe.pruefeZeit(any(), anyInt(), anyInt())).thenReturn(ZeitpruefungResult.PLAUSIBEL);
    }

    private void zweiLaeufe(String formel) {
        wettkampf(formel);
        erster = wk.getLaufliste().add(Integer.MAX_VALUE);
        erster.setSchwimmer(max, 0, 1);
        wk.getLaufliste().add(Integer.MAX_VALUE).setSchwimmer(kim, 1, 2);
    }

    private void eineRunde() {
        wettkampf(FormelILSFinals.ID);
        erster = wk.getLaufliste().add(Integer.MAX_VALUE);
        erster.setSchwimmer(max, 1, 1);
        runde = wk.getLauflisteOW().addDisziplin(0, true, 1, 0);
        runde.laeufe.add(new OWLauf<>(wk, runde.getId(), erster));
    }

    private void oeffne() {
        presenter = new LaufeingabePresenter(() -> wk, zeiteingabe, () -> zielrichterentscheidMoeglich);
        presenter.setView(view);
        presenter.aktualisiere(REASON_LAUF_LIST_CHANGED);
    }

    private void waehle(int lauf) {
        view.lauf = lauf;
        presenter.laufGewaehlt(lauf);
    }

    @Test
    void ohneLaeufeIstDieEingabeGesperrt() {
        wettkampf(FormelDLRG2007.ID);

        oeffne();

        assertFalse(view.aktiv);
        assertEquals(0, view.bahnen);
    }

    @Test
    void dieLaeufeWerdenMitIhrenNamenAngebotenUndDerErsteGewaehlt() {
        zweiLaeufe(FormelDLRG2007.ID);

        oeffne();

        assertTrue(view.aktiv);
        List<String> namen = wk.getLaufliste().getLaufliste().stream()
                .map(l -> l.getName(wk.getHeatsNumberingScheme())).toList();
        assertEquals(namen, view.laeufe);
        assertEquals(0, view.lauf);
    }

    @Test
    void dieBahnenZeigenDieSchwimmerDesLaufs() {
        zweiLaeufe(FormelDLRG2007.ID);
        max.setZeit(0, 7000);

        oeffne();

        assertEquals(BAHNEN, view.bahnen);
        assertTrue(view.nachZeiten);
        assertEquals(I18n.get("Lane"), view.sortierung);
        assertEquals(new BahnEntry(max.getName(), "DLRG Nord", max.getAK() + " " + I18n.geschlechtToString(max),
                                   StartnumberFormatManager.format(max), 7000, true,
                                   PenaltyUtils.getPenaltyShortText(max.getAkkumulierteStrafe(0), max.getAK()), false),
                     view.zeilen.get(1));
        assertEquals(BahnEntry.leer(false), view.zeilen.get(0));
        assertSame(max, presenter.getSchwimmer(1));
        assertNull(presenter.getSchwimmer(0));
    }

    @Test
    void dieKopfzeileZeigtDisziplinUndAltersklasseDesGewaehltenLaufs() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();

        waehle(0);
        assertEquals(List.of(erster.getDisziplin(), erster.getAltersklasse(false)), view.kopf);
        assertEquals(List.of(false, true), view.blaettern);

        waehle(1);
        assertEquals(List.of(true, false), view.blaettern);
        assertSame(kim, presenter.getSchwimmer(2));
        assertEquals(1, presenter.getDisziplin(2));
    }

    @Test
    void eineEingegebeneZeitGehtUeberDieZeiteingabeZurDisziplinDesLaufs() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();
        waehle(1);
        view.zeiten.put(2, 7000);

        presenter.zeitGeaendert(2);

        verify(zeiteingabe).setZeit(kim, 1, 7000);
        assertEquals(false, view.zeitlimit.get(2));
    }

    @Test
    void nachPlaetzenGibtEsKeineZeitfelderUndKeinZeitlimit() {
        zweiLaeufe(FormelILSOutdoor.ID);
        oeffne();
        view.zeiten.put(1, 3);

        presenter.zeitGeaendert(1);

        assertFalse(view.nachZeiten);
        assertFalse(presenter.isNachZeiten());
        verify(zeiteingabe).setZeit(max, 0, 3);
        assertFalse(view.zeitlimit.containsKey(1));
    }

    @Test
    void eineGeaenderteLauflisteBehaeltDenGewaehltenLauf() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();
        waehle(1);

        presenter.aktualisiere(REASON_LAUF_LIST_CHANGED);

        assertEquals(1, view.lauf);
        assertEquals(2, view.laeufeGezeigt);
    }

    @Test
    void eineKuerzereLauflisteWaehltDenLetztenLauf() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();
        waehle(1);
        wk.getLaufliste().remove(1);

        presenter.aktualisiere(REASON_LAUF_LIST_CHANGED);

        assertEquals(0, view.lauf);
        assertSame(max, presenter.getSchwimmer(1));
        assertEquals(max.getName(), view.zeilen.get(1).name());
    }

    @Test
    void ohneGeaenderteLauflisteWerdenDieLaeufeNichtNeuAngeboten() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();
        max.setZeit(0, 7500);

        presenter.aktualisiere(REASON_POINTS_CHANGED);

        assertEquals(1, view.laeufeGezeigt);
        assertEquals(7500, view.zeilen.get(1).zeit());
    }

    @Test
    void ohneSchwimmerWirdNichtGefragt() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();

        assertTrue(presenter.bestaetigeZeit(0));
        assertEquals(List.of(), view.nachgefragt);
    }

    @Test
    void eineAbgelehnteSchnelleZeitWirdZurKorrekturMarkiert() {
        zweiLaeufe(FormelDLRG2007.ID);
        max.setZeit(0, 5000);
        oeffne();
        when(zeiteingabe.pruefeZeit(max, 0, 5000)).thenReturn(ZeitpruefungResult.SCHNELLER_ALS_REKORD);
        view.bestaetigt = false;

        assertFalse(presenter.bestaetigeZeit(1));
        assertEquals(List.of(5000), view.nachgefragt);
        assertEquals(List.of(1), view.markiert);
    }

    @Test
    void eineBestaetigteSchnelleZeitBleibt() {
        zweiLaeufe(FormelDLRG2007.ID);
        max.setZeit(0, 5000);
        oeffne();
        when(zeiteingabe.pruefeZeit(max, 0, 5000)).thenReturn(ZeitpruefungResult.SCHNELLER_ALS_REKORD);

        assertTrue(presenter.bestaetigeZeit(1));
        assertEquals(List.of(), view.markiert);
    }

    @Test
    void einePlausibleZeitWirdNichtNachgefragt() {
        zweiLaeufe(FormelDLRG2007.ID);
        max.setZeit(0, 7000);
        oeffne();

        assertTrue(presenter.bestaetigeZeit(1));
        assertEquals(List.of(), view.nachgefragt);
    }

    @Test
    void derZieleinlaufKommtErstWennAlleZeitenDesLaufsDaSind() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();
        assertEquals(List.of(false, false), view.aktionen);

        presenter.zeigeZieleinlauf();
        assertEquals(1, view.fehlendeZeiten);
        assertNull(view.zieleinlauf);

        max.setZeit(0, 7000);
        presenter.strafeGeaendert(1);
        assertEquals(List.of(true, false), view.aktionen);

        presenter.zeigeZieleinlauf();
        assertSame(erster, view.zieleinlauf);
    }

    @Test
    void derZielrichterentscheidFolgtDemPlugin() {
        zweiLaeufe(FormelDLRG2007.ID);
        zielrichterentscheidMoeglich = true;

        oeffne();

        assertEquals(List.of(false, true), view.aktionen);
    }

    @Test
    void strafenGehoerenZurDisziplinDesLaufs() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();

        assertFalse(presenter.setStrafen(1, new LinkedList<>()));
        presenter.addStrafe(1, Strafe.DISQUALIFIKATION);
        presenter.strafeGeaendert(1);

        assertEquals(List.of(Strafe.DISQUALIFIKATION), max.getStrafen(0));
        assertEquals(PenaltyUtils.getPenaltyShortText(max.getAkkumulierteStrafe(0), max.getAK()), view.strafen.get(1));
        assertTrue(presenter.setStrafen(1, new LinkedList<>()));
        assertEquals(List.of(), max.getStrafen(0));
    }

    @Test
    void dieEditorenOeffnenFuerDieDisziplinDesLaufs() {
        zweiLaeufe(FormelDLRG2007.ID);
        oeffne();

        presenter.oeffneStrafen(1);
        presenter.oeffneStrafpunkte(1);
        presenter.oeffneStrafcode(1);
        presenter.oeffneMittelzeit(1);

        assertEquals(List.of("strafen Muster 0", "strafpunkte Muster 0", "strafcode Muster 0", "mittelzeit Muster 0 1"),
                     view.geoeffnet);
        assertEquals(List.of(), view.fokussiert);
    }

    @Test
    void inRundenGehoertDieZeitZurRunde() {
        eineRunde();
        oeffne();
        view.zeiten.put(1, 7000);

        presenter.zeitGeaendert(1);

        verify(zeiteingabe).setZeit(max, runde, 7000);
        assertEquals(1, presenter.getDisziplin(1));
        assertEquals(1, view.laeufe.size());
    }

    @Test
    void inRundenZeigenDieBahnenDieZeitDerRunde() {
        eineRunde();
        max.setZeit(runde.getId(), 7000);

        oeffne();

        assertEquals(7000, view.zeilen.get(1).zeit());
        assertEquals(I18n.getAgeGroupAsString(max), view.zeilen.get(1).altersklasse());
        assertEquals(BahnEntry.leer(null), view.zeilen.get(0));
    }

    @Test
    void inRundenGehenStrafenZurRundeUndEsGibtKeinenZielrichterentscheid() {
        eineRunde();
        zielrichterentscheidMoeglich = true;
        oeffne();

        presenter.addStrafe(1, Strafe.DISQUALIFIKATION);

        assertEquals(List.of(Strafe.DISQUALIFIKATION), max.getEingabe(runde.getId(), false).getStrafen());
        assertEquals(List.of(), max.getStrafen(1));
        assertEquals(List.of(false, false), view.aktionen);
    }

    @Test
    void inRundenOeffnenDieEditorenFuerDieRundeUndKehrenZurBahnZurueck() {
        eineRunde();
        oeffne();

        presenter.oeffneStrafen(1);
        presenter.oeffneStrafpunkte(1);
        presenter.oeffneStrafcode(1);
        presenter.oeffneMittelzeit(1);

        String id = runde.getId();
        assertEquals(List.of("strafen Muster " + id, "strafpunkte Muster " + id, "strafcode Muster " + id),
                     view.geoeffnet);
        assertEquals(List.of(1, 1, 1), view.fokussiert);
    }

    private static final class AufzeichnendeView implements LaufeingabeView {
        boolean aktiv = true;
        int bahnen;
        boolean nachZeiten;
        String sortierung;
        List<String> laeufe = List.of();
        int laeufeGezeigt;
        int lauf = -1;
        List<String> kopf;
        List<Boolean> blaettern;
        List<Boolean> aktionen;
        final Map<Integer, BahnEntry> zeilen = new HashMap<>();
        final Map<Integer, String> strafen = new HashMap<>();
        final Map<Integer, Boolean> zeitlimit = new HashMap<>();
        final Map<Integer, Integer> zeiten = new HashMap<>();
        final List<Integer> nachgefragt = new ArrayList<>();
        boolean bestaetigt = true;
        final List<Integer> markiert = new ArrayList<>();
        final List<Integer> fokussiert = new ArrayList<>();
        int fehlendeZeiten;
        Object zieleinlauf;
        final List<String> geoeffnet = new ArrayList<>();

        @Override
        public int getLauf() {
            return lauf;
        }

        @Override
        public int getLaufanzahl() {
            return laeufe.size();
        }

        @Override
        public int getZeit(int bahn) {
            return zeiten.getOrDefault(bahn, 0);
        }

        @Override
        public void setAktiv(boolean aktiv) {
            this.aktiv = aktiv;
        }

        @Override
        public void zeigeBahnen(int anzahl, boolean nachZeiten, String sortierung) {
            bahnen = anzahl;
            this.nachZeiten = nachZeiten;
            this.sortierung = sortierung;
            zeilen.clear();
        }

        @Override
        public void zeigeLaeufe(List<String> namen, int gewaehlt) {
            laeufe = List.copyOf(namen);
            laeufeGezeigt++;
            if (gewaehlt >= namen.size()) {
                throw new IllegalArgumentException("setSelectedIndex: " + gewaehlt + " out of bounds");
            }
            lauf = gewaehlt >= 0 ? gewaehlt : (namen.isEmpty() ? -1 : 0);
        }

        @Override
        public void zeigeLauf(String disziplin, String altersklasse) {
            kopf = List.of(disziplin, altersklasse);
        }

        @Override
        public void zeigeBlaettern(boolean zurueck, boolean weiter) {
            blaettern = List.of(zurueck, weiter);
        }

        @Override
        public void zeigeBahn(int bahn, BahnEntry inhalt) {
            zeilen.put(bahn, inhalt);
        }

        @Override
        public void zeigeStrafe(int bahn, String strafe) {
            strafen.put(bahn, strafe);
        }

        @Override
        public void zeigeZeitlimit(int bahn, boolean ueberschritten) {
            zeitlimit.put(bahn, ueberschritten);
        }

        @Override
        public void zeigeAktionen(boolean zieleinlauf, boolean zielrichterentscheid) {
            aktionen = List.of(zieleinlauf, zielrichterentscheid);
        }

        @Override
        public boolean bestaetigeZeit(ASchwimmer s, int zeit) {
            nachgefragt.add(zeit);
            return bestaetigt;
        }

        @Override
        public void markiereZeit(int bahn) {
            markiert.add(bahn);
        }

        @Override
        public void fokussiere(int bahn) {
            fokussiert.add(bahn);
        }

        @Override
        public void meldeFehlendeZeiten() {
            fehlendeZeiten++;
        }

        @Override
        public void oeffneZieleinlauf(Lauf<?> lauf) {
            zieleinlauf = lauf;
        }

        @Override
        public void oeffneZieleinlauf(OWLauf<?> lauf) {
            zieleinlauf = lauf;
        }

        private void oeffne(String was, ASchwimmer s, Object wo) {
            geoeffnet.add(was + " " + ((Teilnehmer) s).getNachname() + " " + wo);
        }

        @Override
        public void oeffneStrafen(ASchwimmer s, int disziplin) {
            oeffne("strafen", s, disziplin);
        }

        @Override
        public void oeffneStrafen(ASchwimmer s, String runde) {
            oeffne("strafen", s, runde);
        }

        @Override
        public void oeffneStrafpunkte(ASchwimmer s, int disziplin) {
            oeffne("strafpunkte", s, disziplin);
        }

        @Override
        public void oeffneStrafpunkte(ASchwimmer s, String runde) {
            oeffne("strafpunkte", s, runde);
        }

        @Override
        public void oeffneStrafcode(ASchwimmer s, int disziplin) {
            oeffne("strafcode", s, disziplin);
        }

        @Override
        public void oeffneStrafcode(ASchwimmer s, String runde) {
            oeffne("strafcode", s, runde);
        }

        @Override
        public void oeffneMittelzeit(ASchwimmer s, int disziplin, int bahn) {
            oeffne("mittelzeit", s, disziplin + " " + bahn);
        }
    }
}
