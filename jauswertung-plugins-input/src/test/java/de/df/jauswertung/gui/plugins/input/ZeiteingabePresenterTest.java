package de.df.jauswertung.gui.plugins.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jauswertung.util.ergebnis.FormelILSOutdoor;

class ZeiteingabePresenterTest {

    private static final int REC = 6000;

    private final ZeiteingabeService zeiteingabe = mock(ZeiteingabeService.class);
    private AufzeichnendeView view;
    private final List<String> strafenGemeldet = new ArrayList<>();
    private EinzelWettkampf wk;
    private Teilnehmer max;
    private Teilnehmer kurz;
    private ZeiteingabePresenter presenter;

    @BeforeEach
    void oeffne() {
        oeffne(FormelDLRG2007.ID);
    }

    private void oeffne(String formel) {
        Disziplin[] zwei = { new Disziplin("Kraul", REC, 50, 1), new Disziplin("Brust", REC, 50, 1) };
        Disziplin[] eine = { new Disziplin("Rücken", REC, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(2, true, formel);
        Altersklasse ak = new Altersklasse("AK 12", new Disziplin[][] { zwei, zwei }, false);
        ak.setDisciplineChoiceAllowed(true);
        regelwerk.setAk(0, ak);
        regelwerk.setAk(1, new Altersklasse("AK 10", new Disziplin[][] { eine, eine }, false));
        wk = new EinzelWettkampf(regelwerk, new Strafen());
        max = wk.createTeilnehmer("", "Muster", "Max", 2010, true, "DLRG Nord", 0, "");
        max.setDisciplineChoice(new boolean[] { true, false });
        wk.addSchwimmer(max);
        kurz = wk.createTeilnehmer("", "Kurz", "Kim", 2014, true, "DLRG Süd", 1, "");
        wk.addSchwimmer(kurz);
        when(zeiteingabe.pruefeZeit(any(), anyInt(), anyInt())).thenReturn(ZeitpruefungResult.PLAUSIBEL);

        view = new AufzeichnendeView();
        presenter = new ZeiteingabePresenter(() -> wk, zeiteingabe,
                (s, d) -> strafenGemeldet.add(((Teilnehmer) s).getNachname() + ":" + d));
        presenter.setView(view);
        presenter.aendereZeilen();
        presenter.aktualisiere();
    }

    private void startnummer(int zeile, ASchwimmer s) {
        view.startnummer(zeile, String.valueOf(s.getStartnummer()), true, s.getStartnummer());
        presenter.startnummerGeaendert(zeile);
    }

    @Test
    void einGefundenerSchwimmerZeigtSeineDatenUndSeineZeit() {
        max.setZeit(0, 7000);

        startnummer(0, max);

        assertEquals(new ZeiteingabeEntry(max.getName(), false, "DLRG Nord", I18n.getAgeGroupAsString(max), "Kraul",
                                          7000, true,
                                          PenaltyUtils.getPenaltyShortText(max.getAkkumulierteStrafe(0), max.getAK()), true),
                     view.zeilen.get(0));
        assertTrue(view.mitEingabe.get(0));
        assertTrue(view.status.fehlerfrei());
    }

    @Test
    void eineUnbekannteStartnummerWirdGemeldet() {
        view.startnummer(0, "999", true, 999);
        presenter.startnummerGeaendert(0);

        assertEquals(I18n.get("NotFound"), view.zeilen.get(0).name());
        assertFalse(view.zeilen.get(0).eingabeAktiv());
        assertTrue(view.status.startnummern());
    }

    @Test
    void eineLeereStartnummerIstKeinFehler() {
        view.startnummer(0, "", true, 0);
        presenter.startnummerGeaendert(0);

        assertEquals("", view.zeilen.get(0).name());
        assertTrue(view.status.fehlerfrei());
    }

    @Test
    void eineUngueltigeStartnummerLaesstDieStrafeStehen() {
        view.startnummer(0, "x", false, 0);
        presenter.startnummerGeaendert(0);

        assertEquals(I18n.get("NoNumberFormat"), view.zeilen.get(0).name());
        assertNull(view.zeilen.get(0).strafe());
        assertTrue(view.status.startnummern());
        assertNull(presenter.getSchwimmer(0));
    }

    @Test
    void einSchwimmerErscheintNurInEinerZeile() {
        startnummer(0, max);

        startnummer(1, max);

        assertEquals(I18n.get("AlreadyShown"), view.zeilen.get(1).name());
        assertTrue(view.zeilen.get(1).doppelt());
        assertNull(presenter.getSchwimmer(1));
        assertTrue(view.status.startnummern());
    }

    @Test
    void eineNichtGewaehlteDisziplinSperrtDieEingabe() {
        presenter.disziplinGewaehlt(1);

        startnummer(0, max);

        assertEquals("Brust", view.zeilen.get(0).disziplin());
        assertFalse(view.zeilen.get(0).eingabeAktiv());
        assertTrue(view.status.teilnahme());
    }

    @Test
    void eineFehlendeDisziplinWirdGemeldet() {
        presenter.disziplinGewaehlt(1);

        startnummer(0, kurz);

        assertEquals("", view.zeilen.get(0).disziplin());
        assertTrue(view.status.disziplinen());
    }

    @Test
    void eineGueltigeZeitGehtUeberDieZeiteingabeOhneDasFeldNeuZuSetzen() {
        startnummer(0, max);
        view.zeit(0, true, 7000);

        presenter.zeitGeaendert(0);

        verify(zeiteingabe).setZeit(max, 0, 7000);
        assertFalse(view.mitEingabe.get(0));
    }

    @Test
    void eineUngueltigeZeitWirdNichtGespeichertUndGemeldet() {
        startnummer(0, max);
        view.zeit(0, false, 0);

        presenter.zeitGeaendert(0);

        verify(zeiteingabe, never()).setZeit(any(ASchwimmer.class), anyInt(), anyInt());
        assertTrue(view.status.zeiten());
        assertFalse(view.status.fehlerfrei());
    }

    @Test
    void ohneSchwimmerWirdNichtGefragt() {
        assertTrue(presenter.bestaetigeZeit(0));
        assertEquals(List.of(), view.nachgefragt);
    }

    @Test
    void eineAbgelehnteSchnelleZeitWirdZurKorrekturMarkiert() {
        max.setZeit(0, 5000);
        startnummer(0, max);
        when(zeiteingabe.pruefeZeit(max, 0, 5000)).thenReturn(ZeitpruefungResult.SCHNELLER_ALS_REKORD);
        view.bestaetigt = false;

        assertFalse(presenter.bestaetigeZeit(0));
        assertEquals(List.of(max.getName() + ":5000"), view.nachgefragt);
        assertEquals(List.of(0), view.markiert);
    }

    @Test
    void eineBestaetigteSchnelleZeitBleibt() {
        max.setZeit(0, 5000);
        startnummer(0, max);
        when(zeiteingabe.pruefeZeit(max, 0, 5000)).thenReturn(ZeitpruefungResult.SCHNELLER_ALS_REKORD);

        assertTrue(presenter.bestaetigeZeit(0));
        assertEquals(List.of(), view.markiert);
    }

    @Test
    void eineAndereDisziplinZeigtAlleZeilenNeu() {
        startnummer(0, max);
        max.setZeit(1, 8000);
        max.setDisciplineChoice(new boolean[] { true, true });

        presenter.disziplinGewaehlt(1);

        assertEquals(8000, view.zeilen.get(0).zeit());
        assertTrue(view.mitEingabe.get(0));
        assertEquals(1, presenter.getDisziplin());
    }

    @Test
    void dieDisziplinenWerdenNurBeiGeaenderterAnzahlNeuGezeigt() {
        assertEquals(List.of("2/0"), view.disziplinen);
        assertTrue(view.aktiv);

        presenter.aktualisiere();

        assertEquals(List.of("2/0"), view.disziplinen);
    }

    @Test
    void beiWettkaempfenMitLaeufenIstDieEingabeGesperrt() {
        oeffne(FormelILSFinals.ID);

        assertFalse(view.aktiv);
    }

    @Test
    void neueZeilenWerdenLeerAngelegt() {
        view.zeilenanzahl = 7;

        presenter.aendereZeilen();

        assertEquals(List.of("5:true", "7:true"), view.zeilenAufgebaut);
        assertEquals("", view.zeilen.get(6).name());
    }

    @Test
    void beiPlatzierungenWerdenDieZeilenOhneZeitenAufgebaut() {
        oeffne(FormelILSOutdoor.ID);

        assertEquals(List.of("5:false"), view.zeilenAufgebaut);
    }

    @Test
    void strafenOhneAenderungWerdenNichtGesetzt() {
        startnummer(0, max);

        assertFalse(presenter.setStrafen(0, List.of()));
        assertTrue(presenter.setStrafen(0, List.of(Strafe.DISQUALIFIKATION)));
        assertEquals(List.of(Strafe.DISQUALIFIKATION), max.getStrafen(0));
    }

    @Test
    void eineStrafeGehoertZurGewaehltenDisziplin() {
        startnummer(0, max);

        presenter.addStrafe(0, Strafe.DISQUALIFIKATION);

        assertEquals(List.of(Strafe.DISQUALIFIKATION), max.getStrafen(0));
        assertEquals(List.of(), max.getStrafen(1));
    }

    @Test
    void entfernteStrafenWerdenGemeldet() {
        startnummer(0, max);
        max.addStrafe(0, Strafe.DISQUALIFIKATION);

        presenter.entferneStrafen(0);

        assertEquals(List.of(), max.getStrafen(0));
        assertEquals(List.of("Muster:0"), strafenGemeldet);
        assertFalse(view.mitEingabe.get(0));
    }

    @Test
    void dieEditorenOeffnenSichFuerDenSchwimmerDerZeile() {
        startnummer(0, max);

        presenter.oeffneStrafen(0);
        presenter.oeffneStrafpunkte(0);
        presenter.oeffneStrafcode(0);
        presenter.oeffneMittelzeit(0);

        assertEquals(List.of("Strafen:Muster:0", "Strafpunkte:Muster:0", "Strafcode:Muster:0", "Mittelzeit:Muster:0"),
                     view.editoren);
    }

    private static final class AufzeichnendeView implements ZeiteingabeView {

        int zeilenanzahl = 5;
        final Map<Integer, String> startnummerText = new HashMap<>();
        final Map<Integer, Boolean> startnummerGueltig = new HashMap<>();
        final Map<Integer, Integer> startnummern = new HashMap<>();
        final Map<Integer, Boolean> zeitGueltig = new HashMap<>();
        final Map<Integer, Integer> zeiten = new HashMap<>();
        boolean bestaetigt = true;

        boolean aktiv;
        final List<String> disziplinen = new ArrayList<>();
        final List<String> zeilenAufgebaut = new ArrayList<>();
        final Map<Integer, ZeiteingabeEntry> zeilen = new HashMap<>();
        final Map<Integer, Boolean> mitEingabe = new HashMap<>();
        ZeiteingabeStatus status;
        final List<String> nachgefragt = new ArrayList<>();
        final List<Integer> markiert = new ArrayList<>();
        final List<String> editoren = new ArrayList<>();

        void startnummer(int zeile, String text, boolean gueltig, int nummer) {
            startnummerText.put(zeile, text);
            startnummerGueltig.put(zeile, gueltig);
            startnummern.put(zeile, nummer);
        }

        void zeit(int zeile, boolean gueltig, int zeit) {
            zeitGueltig.put(zeile, gueltig);
            zeiten.put(zeile, zeit);
        }

        @Override
        public int getZeilenanzahl() {
            return zeilenanzahl;
        }

        @Override
        public String getStartnummerText(int zeile) {
            return startnummerText.getOrDefault(zeile, "");
        }

        @Override
        public boolean isStartnummerGueltig(int zeile) {
            return startnummerGueltig.getOrDefault(zeile, true);
        }

        @Override
        public int getStartnummer(int zeile) {
            return startnummern.getOrDefault(zeile, 0);
        }

        @Override
        public boolean isZeitGueltig(int zeile) {
            return zeitGueltig.getOrDefault(zeile, true);
        }

        @Override
        public int getZeit(int zeile) {
            return zeiten.getOrDefault(zeile, 0);
        }

        @Override
        public void setAktiv(boolean value) {
            aktiv = value;
        }

        @Override
        public void zeigeDisziplinen(int anzahl, int gewaehlt) {
            disziplinen.add(anzahl + "/" + gewaehlt);
        }

        @Override
        public void zeigeZeilen(int anzahl, boolean nachZeiten) {
            zeilenAufgebaut.add(anzahl + ":" + nachZeiten);
        }

        @Override
        public void zeigeZeile(int zeile, ZeiteingabeEntry inhalt, boolean eingabe) {
            zeilen.put(zeile, inhalt);
            mitEingabe.put(zeile, eingabe);
        }

        @Override
        public void zeigeStatus(ZeiteingabeStatus value) {
            status = value;
        }

        @Override
        public boolean bestaetigeZeit(ASchwimmer s, int zeit) {
            nachgefragt.add(s.getName() + ":" + zeit);
            return bestaetigt;
        }

        @Override
        public void markiereZeit(int zeile) {
            markiert.add(zeile);
        }

        @Override
        public void oeffneStrafen(ASchwimmer s, int disziplin) {
            editoren.add("Strafen:" + ((Teilnehmer) s).getNachname() + ":" + disziplin);
        }

        @Override
        public void oeffneStrafpunkte(ASchwimmer s, int disziplin) {
            editoren.add("Strafpunkte:" + ((Teilnehmer) s).getNachname() + ":" + disziplin);
        }

        @Override
        public void oeffneStrafcode(ASchwimmer s, int disziplin) {
            editoren.add("Strafcode:" + ((Teilnehmer) s).getNachname() + ":" + disziplin);
        }

        @Override
        public void oeffneMittelzeit(ASchwimmer s, int disziplin) {
            editoren.add("Mittelzeit:" + ((Teilnehmer) s).getNachname() + ":" + disziplin);
        }
    }
}
