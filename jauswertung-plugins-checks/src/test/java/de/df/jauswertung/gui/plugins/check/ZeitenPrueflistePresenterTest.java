package de.df.jauswertung.gui.plugins.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.core.zeiteingabe.ZeitpruefungResult;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.format.StartnumberFormatManager;
import de.df.jauswertung.util.valueobjects.TimeStatus;
import de.df.jutils.util.StringTools;

class ZeitenPrueflistePresenterTest {

    private static final int REC = 6000;
    private static final int NORMAL = 7000;
    private static final int SCHNELL = 5000;

    private final ZeiteingabeService zeiteingabe = mock(ZeiteingabeService.class);
    private final AufzeichnendeView view = new AufzeichnendeView();
    private final List<ASchwimmer> bearbeitet = new ArrayList<>();
    private EinzelWettkampf wk;

    @BeforeEach
    void wettkampf() {
        Disziplin[] disziplinen = { new Disziplin("Kraul", REC, 50, 1), new Disziplin("Brust", REC, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        Altersklasse ak = new Altersklasse("AK 12", new Disziplin[][] { disziplinen, disziplinen }, false);
        ak.setDisciplineChoiceAllowed(true);
        regelwerk.setAk(0, ak);
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        when(zeiteingabe.pruefeZeit(any(), anyInt(), anyInt())).thenReturn(ZeitpruefungResult.PLAUSIBEL);
    }

    private Teilnehmer schwimmer(String name, int zeitA, int zeitB) {
        Teilnehmer t = wk.createTeilnehmer("", name, "Vorname", 2000, false, "DLRG Nord", 0, "");
        t.setDisciplineChoice(0, true);
        t.setDisciplineChoice(1, true);
        t.setZeit(0, zeitA);
        t.setZeit(1, zeitB);
        t.setMeldezeit(0, zeitA);
        t.setMeldezeit(1, zeitB);
        wk.addSchwimmer(t);
        return t;
    }

    private static String keineStrafe(ASchwimmer s) {
        return PenaltyUtils.getPenaltyShortText(s.getAkkumulierteStrafe(0), s.getAK());
    }

    private ZeitenPrueflistePresenter presenter(ZeitartStrategy art) {
        ZeitenPrueflistePresenter presenter = new ZeitenPrueflistePresenter(art, () -> wk, bearbeitet::add);
        presenter.setView(view);
        presenter.aktualisiereDaten();
        return presenter;
    }

    private ZeitenPrueflistePresenter ergebniszeiten() {
        return presenter(new ErgebniszeitenStrategy(zeiteingabe));
    }

    @Test
    void zeigtJeDisziplinDieAuffaelligenSchwimmerMitIhrerZeit() {
        Teilnehmer schnell = schwimmer("Schnell", SCHNELL, NORMAL);
        schwimmer("Normal", NORMAL, NORMAL);

        ergebniszeiten().zeige();

        assertEquals(2, view.disziplinen);
        assertTrue(view.mitStrafen);
        assertEquals(List.of(new ZeitenPrueflisteEntry(StartnumberFormatManager.format(schnell), schnell.getName(),
                                       "DLRG Nord", I18n.getAgeGroupAsString(schnell), true, "Kraul", TimeStatus.FAST,
                                       SCHNELL, keineStrafe(schnell), StringTools.zeitString(REC))),
                     view.zeilen.get(0));
        assertEquals(List.of(), view.zeilen.get(1));
    }

    @Test
    void ohneAuffaelligeZeitenWirdNichtsGezeigt() {
        schwimmer("Normal", NORMAL, NORMAL);

        ergebniszeiten().zeige();

        assertEquals(List.of(), view.zeilen);
    }

    @Test
    void meldezeitenZeigenDieMeldezeitOhneStrafen() {
        Teilnehmer t = schwimmer("Gemeldet", 0, NORMAL);
        t.setZeit(0, NORMAL);

        presenter(new MeldezeitenStrategy()).zeige();

        assertFalse(view.mitStrafen);
        assertEquals(0, view.zeilen.get(0).get(0).zeit());
    }

    @Test
    void eineEingegebeneZeitGehtUeberDieZeiteingabe() {
        Teilnehmer t = schwimmer("Schnell", SCHNELL, NORMAL);
        ZeitenPrueflistePresenter presenter = ergebniszeiten();

        presenter.zeitEingegeben(0, 0, NORMAL);

        verify(zeiteingabe).setZeit(t, 0, NORMAL);
    }

    @Test
    void eineEingegebeneMeldezeitWirdBeimSchliessenGemeldet() {
        Teilnehmer t = schwimmer("Fehlt", 0, NORMAL);
        ZeitenPrueflistePresenter presenter = presenter(new MeldezeitenStrategy());

        presenter.zeitEingegeben(0, 0, NORMAL);

        assertEquals(NORMAL, t.getMeldezeit(0));
        assertTrue(presenter.hasChanged());
        presenter.unsetChanged();
        assertFalse(presenter.hasChanged());
    }

    @Test
    void einePlausibleZeitWirdNichtNachgefragt() {
        schwimmer("Schnell", SCHNELL, NORMAL);

        ergebniszeiten().zeitVerlassen(0, 0);

        assertEquals(List.of(), view.nachgefragt);
    }

    @Test
    void eineBestaetigteSchnelleZeitBleibt() {
        Teilnehmer t = schwimmer("Schnell", SCHNELL, NORMAL);
        when(zeiteingabe.pruefeZeit(t, 0, SCHNELL)).thenReturn(ZeitpruefungResult.SCHNELLER_ALS_REKORD);
        view.bestaetigt = true;

        ergebniszeiten().zeitVerlassen(0, 0);

        assertEquals(List.of(t.getName() + ":" + SCHNELL), view.nachgefragt);
        assertEquals(List.of(), view.markiert);
    }

    @Test
    void eineAbgelehnteSchnelleZeitWirdZurKorrekturMarkiert() {
        Teilnehmer t = schwimmer("Schnell", SCHNELL, NORMAL);
        when(zeiteingabe.pruefeZeit(t, 0, SCHNELL)).thenReturn(ZeitpruefungResult.SCHNELLER_ALS_REKORD);
        view.bestaetigt = false;

        ergebniszeiten().zeitVerlassen(0, 0);

        assertEquals(List.of("0/0"), view.markiert);
    }

    @Test
    void nachDemBearbeitenWirdDerSchwimmerGemeldet() {
        Teilnehmer t = schwimmer("Schnell", SCHNELL, NORMAL);

        ergebniszeiten().bearbeite(0, 0);

        assertEquals(List.of(t), view.bearbeitet);
        assertEquals(List.of(t), bearbeitet);
    }

    @Test
    void strafenWerdenFuerDenSchwimmerDerZeileVergeben() {
        Teilnehmer t = schwimmer("Schnell", SCHNELL, NORMAL);

        ergebniszeiten().vergebeStrafe(0, 0);

        assertEquals(List.of(t.getName() + ":0"), view.strafenVergeben);
    }

    @Test
    void strafenWerdenNurBeiErgebniszeitenAktualisiert() {
        schwimmer("Schnell", SCHNELL, NORMAL);
        ergebniszeiten().zeigeStrafen();
        assertEquals(List.of("0/0:" + keineStrafe(wk.getSchwimmer().getFirst())), view.strafen);

        view.strafen.clear();
        presenter(new MeldezeitenStrategy()).zeigeStrafen();
        assertEquals(List.of(), view.strafen);
    }

    @Test
    void einGepruefterSchwimmerBleibtMitNeuemStatus() {
        Teilnehmer t = schwimmer("Schnell", SCHNELL, NORMAL);
        ZeitenPrueflistePresenter presenter = ergebniszeiten();
        t.setZeit(0, NORMAL);

        presenter.pruefe(t);
        presenter.zeige();

        assertEquals(TimeStatus.NORMAL, view.zeilen.get(0).get(0).status());
    }

    private static final class AufzeichnendeView implements ZeitenPrueflisteView {

        int disziplinen;
        boolean mitStrafen;
        List<List<ZeitenPrueflisteEntry>> zeilen = List.of();
        boolean bestaetigt = true;
        final List<String> nachgefragt = new ArrayList<>();
        final List<String> markiert = new ArrayList<>();
        final List<String> strafen = new ArrayList<>();
        final List<String> strafenVergeben = new ArrayList<>();
        final List<ASchwimmer> bearbeitet = new ArrayList<>();

        @Override
        public void zeige(int anzahl, List<List<ZeitenPrueflisteEntry>> liste, boolean strafen) {
            disziplinen = anzahl;
            zeilen = liste;
            mitStrafen = strafen;
        }

        @Override
        public void zeigeStrafe(int disziplin, int index, String strafe) {
            strafen.add(disziplin + "/" + index + ":" + strafe);
        }

        @Override
        public boolean bestaetigeZeit(ASchwimmer s, int zeit) {
            nachgefragt.add(s.getName() + ":" + zeit);
            return bestaetigt;
        }

        @Override
        public void markiereZeit(int disziplin, int index) {
            markiert.add(disziplin + "/" + index);
        }

        @Override
        public void bearbeite(ASchwimmer s) {
            bearbeitet.add(s);
        }

        @Override
        public void vergebeStrafe(ASchwimmer s, int disziplin) {
            strafenVergeben.add(s.getName() + ":" + disziplin);
        }
    }
}
