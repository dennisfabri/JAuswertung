package de.df.jauswertung.gui.plugins.elektronischezeit;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.lisasp.alphatiming.legacy.api.Heat;

import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelILS;
import de.df.jutils.plugin.IPlugin;
import de.df.jutils.plugin.IPluginManager;

/**
 * Electronic timing stores a time typed for a lane through the service {@code core.zeiteingabe.ZeiteingabeService}
 * and generates reproducible dummy heats from a seed per program start.
 */
class ETDLRGStrategyTest {

    private static final int BAHNEN = 4;

    @Test
    void eineEingegebeneZeitWirdInDerDisziplinDerBahnGespeichertUndGemeldet() {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, 4);
        Teilnehmer schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        wk.getLaufliste().add(Integer.MAX_VALUE).setSchwimmer(schwimmer, 1, 2);
        IPluginManager controller = mock(IPluginManager.class);
        IPlugin plugin = mock(IPlugin.class);
        ZeiteingabeService zeiteingabe = new ZeiteingabeService(new WettkampfSession(wk, (_, _, _, _) -> {
        }), (reason, reasonBits, data, additionalInformation) -> controller.sendDataUpdateEvent(reason, reasonBits,
                data, additionalInformation, plugin));
        ETDLRGStrategy<Teilnehmer> strategy = new ETDLRGStrategy<>(controller, plugin, null, wk, zeiteingabe, 0);

        strategy.setTime(0, 2, 6000);

        assertEquals(6000, schwimmer.getZeit(1));
        verify(controller).sendDataUpdateEvent("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1, plugin);
    }


    @Test
    void gleicherSeedErgibtBeiJedemAufrufDieGleichenZeiten() {
        EinzelWettkampf wk = wettkampf(6000, 10);

        Heat[] erster = strategy(wk, 42).generateHeats();
        Heat[] zweiter = strategy(wk, 42).generateHeats();

        for (int x = 0; x < erster.length; x++) {
            assertArrayEquals(ElectronicHeats.times(erster[x]), ElectronicHeats.times(zweiter[x]));
        }
    }

    @Test
    void zeitenEinesLaufsHaengenNichtVonDenAnderenLaeufenAb() {
        EinzelWettkampf wk = wettkampf(6000, 10);
        Heat[] vorher = strategy(wk, 42).generateHeats();

        wk.getLaufliste().remove(0);
        Heat[] nachher = strategy(wk, 42).generateHeats();

        for (int x = 0; x < nachher.length; x++) {
            assertArrayEquals(ElectronicHeats.times(vorher[x + 1]), ElectronicHeats.times(nachher[x]));
        }
    }

    @Test
    void eineLeereBahnBleibtLeerUndVerschiebtDieZeitenDerAnderenBahnenNicht() {
        EinzelWettkampf wk = wettkampf(6000, 10);
        Heat[] vorher = strategy(wk, 42).generateHeats();

        for (Lauf<Teilnehmer> lauf : wk.getLaufliste().getLaufliste()) {
            lauf.removeSchwimmer(1);
        }
        Heat[] nachher = strategy(wk, 42).generateHeats();

        for (int x = 0; x < nachher.length; x++) {
            long[][] zeitenVorher = ElectronicHeats.times(vorher[x]);
            long[][] zeitenNachher = ElectronicHeats.times(nachher[x]);
            assertEquals(0, bahn(zeitenNachher, 1).length);
            for (int y : new int[] { 0, 2, 3 }) {
                assertArrayEquals(bahn(zeitenVorher, y), bahn(zeitenNachher, y));
            }
        }
    }

    @Test
    void mitRecWertLiegenAlleZeitenZwischenEinfachemUndDoppeltemRecWert() {
        Heat[] heats = strategy(wettkampf(6000, 50), 42).generateHeats();

        int anzahl = 0;
        for (Heat heat : heats) {
            for (long[] bahn : ElectronicHeats.times(heat)) {
                long vorher = 0;
                for (long zeit : bahn) {
                    assertTrue(zeit >= 60000 && zeit <= 120000, "Zeit " + zeit);
                    assertTrue(zeit >= vorher, "Zeiten nicht aufsteigend");
                    vorher = zeit;
                    anzahl++;
                }
            }
        }
        assertTrue(anzahl > 150, "Anzahl " + anzahl);
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1 })
    void ohneRecWertSteigenDieZeitenJeweilsUmDreiBisSechstausend(int rec) {
        Heat[] heats = strategy(wettkampf(rec, 50), 42).generateHeats();

        int anzahl = 0;
        for (Heat heat : heats) {
            for (long[] bahn : ElectronicHeats.times(heat)) {
                long vorher = 0;
                for (long zeit : bahn) {
                    assertTrue(zeit - vorher >= 3000 && zeit - vorher <= 6000, "Schritt " + (zeit - vorher));
                    vorher = zeit;
                    anzahl++;
                }
            }
        }
        assertTrue(anzahl > 150, "Anzahl " + anzahl);
    }

    @Test
    void eineBahnOhneDisziplinErhaeltZeitenWieOhneRecWert() {
        EinzelWettkampf wk = wettkampf(6000, 50);
        for (Lauf<Teilnehmer> lauf : wk.getLaufliste().getLaufliste()) {
            Teilnehmer schwimmer = lauf.getSchwimmer(0);
            lauf.removeSchwimmer(0);
            lauf.setSchwimmer(schwimmer, Lauf.HLW, 0);
        }

        Heat[] heats = strategy(wk, 42).generateHeats();

        int anzahl = 0;
        for (Heat heat : heats) {
            long vorher = 0;
            for (long zeit : bahn(ElectronicHeats.times(heat), 0)) {
                assertTrue(zeit - vorher >= 3000 && zeit - vorher <= 6000, "Schritt " + (zeit - vorher));
                vorher = zeit;
                anzahl++;
            }
        }
        assertTrue(anzahl > 40, "Anzahl " + anzahl);
    }

    @Test
    void jedeBahnNutztDenRecWertIhrerDisziplinUndIhresGeschlechts() {
        int[] weiblich = { 3000, 15000 };
        int[] maennlich = { 7000, 31000 };
        Heat[] heats = strategy(wettkampf(weiblich, maennlich, 50), 42).generateHeats();

        int anzahl = 0;
        for (Heat heat : heats) {
            long[][] zeiten = ElectronicHeats.times(heat);
            for (int y = 0; y < BAHNEN; y++) {
                int rec = (istMaennlich(y) ? maennlich : weiblich)[disziplin(y)];
                for (long zeit : bahn(zeiten, y)) {
                    assertTrue(zeit >= rec * 10L && zeit <= rec * 20L, "Bahn " + y + ": " + zeit);
                    anzahl++;
                }
            }
        }
        assertTrue(anzahl > 150, "Anzahl " + anzahl);
    }

    @Test
    void jederLaufErhaeltEigeneZeiten() {
        EinzelWettkampf wk = wettkampf(6000, 3);
        int[][] nummern = { { 1, 0 }, { 1, 1 }, { 2, 0 } };
        for (int x = 0; x < nummern.length; x++) {
            Lauf<Teilnehmer> lauf = wk.getLaufliste().getLaufliste().get(x);
            lauf.setLaufnummer(nummern[x][0]);
            lauf.setLaufbuchstabe(nummern[x][1]);
        }

        Heat[] heats = strategy(wk, 42).generateHeats();

        assertFalse(Arrays.deepEquals(ElectronicHeats.times(heats[0]), ElectronicHeats.times(heats[1])));
        assertFalse(Arrays.deepEquals(ElectronicHeats.times(heats[0]), ElectronicHeats.times(heats[2])));
        assertFalse(Arrays.deepEquals(ElectronicHeats.times(heats[1]), ElectronicHeats.times(heats[2])));
    }

    @Test
    void einAndererSeedErgibtAndereZeiten() {
        EinzelWettkampf wk = wettkampf(6000, 10);

        Heat[] erster = strategy(wk, 42).generateHeats();
        Heat[] zweiter = strategy(wk, 43).generateHeats();

        for (int x = 0; x < erster.length; x++) {
            assertFalse(Arrays.deepEquals(ElectronicHeats.times(erster[x]), ElectronicHeats.times(zweiter[x])));
        }
    }

    private static boolean istMaennlich(int bahn) {
        return bahn % 2 == 1;
    }

    private static int disziplin(int bahn) {
        return bahn / 2 % 2;
    }

    private static long[] bahn(long[][] zeiten, int bahn) {
        return bahn < zeiten.length ? zeiten[bahn] : new long[0];
    }

    private static ETDLRGStrategy<Teilnehmer> strategy(EinzelWettkampf wk, long seed) {
        return new ETDLRGStrategy<>(mock(IPluginManager.class), mock(IPlugin.class), null, wk,
                mock(ZeiteingabeService.class), seed);
    }

    private static EinzelWettkampf wettkampf(int rec, int laeufe) {
        return wettkampf(new int[] { rec, rec }, new int[] { rec, rec }, laeufe);
    }

    private static EinzelWettkampf wettkampf(int[] recWeiblich, int[] recMaennlich, int laeufe) {
        Disziplin[] weiblich = { new Disziplin("A", recWeiblich[0], 50, 1), new Disziplin("B", recWeiblich[1], 50, 1) };
        Disziplin[] maennlich = { new Disziplin("A", recMaennlich[0], 50, 1),
                new Disziplin("B", recMaennlich[1], 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { weiblich, maennlich }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        wk.setProperty(PropertyConstants.HEATS_LANES, BAHNEN);
        for (int x = 0; x < laeufe; x++) {
            Lauf<Teilnehmer> lauf = wk.getLaufliste().add(Integer.MAX_VALUE);
            for (int y = 0; y < BAHNEN; y++) {
                Teilnehmer schwimmer = wk.createTeilnehmer(x + "-" + y, "Muster", "Max", 2010, istMaennlich(y),
                        "Musterstadt", 0, "");
                wk.addSchwimmer(schwimmer);
                lauf.setSchwimmer(schwimmer, disziplin(y), y);
            }
        }
        return wk;
    }
}
