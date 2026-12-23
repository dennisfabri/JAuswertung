package de.df.jauswertung.core.zeiteingabe;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jauswertung.core.session.ChangeEvents;
import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.laufliste.OWDisziplin;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILS;

class ZeiteingabeTest {

    record Event(String reason, long reasonBits, Object data, Object additionalInformation) {
    }

    private final List<Event> events = new ArrayList<>();
    private final List<Boolean> copyPossibleWhenPublished = new ArrayList<>();
    private WettkampfSession session;
    private Teilnehmer schwimmer;
    private Zeiteingabe zeiteingabe;

    @BeforeEach
    void setUp() {
        Disziplin[] disziplinen = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelILS.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        schwimmer = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(schwimmer);
        ChangeEvents changeEvents = (reason, reasonBits, data, additionalInformation) -> {
            events.add(new Event(reason, reasonBits, data, additionalInformation));
            copyPossibleWhenPublished.add(session.copyWettkampf().isPresent());
        };
        session = new WettkampfSession(wk, changeEvents);
        zeiteingabe = new Zeiteingabe(session, changeEvents);
    }

    @Test
    void dieZeitWirdInDerDisziplinGespeichert() {
        zeiteingabe.setZeit(schwimmer, 1, 6000);

        assertEquals(0, schwimmer.getZeit(0));
        assertEquals(6000, schwimmer.getZeit(1));
    }

    @Test
    void dieAenderungWirdMitSchwimmerUndDisziplinAlsPunkteaenderungGemeldet() {
        zeiteingabe.setZeit(schwimmer, 1, 6000);

        assertEquals(List.of(new Event("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1)), events);
    }

    @Test
    void dieZeitEinerRundeWirdInDerRundeGespeichertUndMitDerDisziplinGemeldet() {
        OWDisziplin<Teilnehmer> runde = new OWDisziplin<>(0, true, 1, 0);

        zeiteingabe.setZeit(schwimmer, runde, 6000);

        assertEquals(6000, schwimmer.getZeit(runde.getId()));
        assertEquals(0, schwimmer.getZeit(1));
        assertEquals(List.of(new Event("ChangeTime", REASON_POINTS_CHANGED, schwimmer, 1)), events);
        assertEquals(List.of(true), copyPossibleWhenPublished);
    }

    @Test
    void dieZeitEinerRundeWirdInnerhalbEinerMarkiertenAenderungGesetzt() {
        AtomicBoolean copyPossibleWhileSetting = new AtomicBoolean(true);
        ASchwimmer mocked = mock(ASchwimmer.class);
        doAnswer(_ -> {
            copyPossibleWhileSetting.set(session.copyWettkampf().isPresent());
            return null;
        }).when(mocked).setZeit(anyString(), anyInt());

        zeiteingabe.setZeit(mocked, new OWDisziplin<>(0, true, 1, 0), 6000);

        assertFalse(copyPossibleWhileSetting.get());
    }

    @Test
    void dieZeitWirdInnerhalbEinerMarkiertenAenderungGesetzt() {
        AtomicBoolean copyPossibleWhileSetting = new AtomicBoolean(true);
        ASchwimmer mocked = mock(ASchwimmer.class);
        doAnswer(_ -> {
            copyPossibleWhileSetting.set(session.copyWettkampf().isPresent());
            return null;
        }).when(mocked).setZeit(anyInt(), anyInt());

        zeiteingabe.setZeit(mocked, 0, 6000);

        assertFalse(copyPossibleWhileSetting.get());
    }

    @Test
    void eineZeitOhneEreignisWirdGespeichertUndNichtGemeldet() {
        zeiteingabe.setZeitWithoutEvent(schwimmer, 1, 6000);

        assertEquals(0, schwimmer.getZeit(0));
        assertEquals(6000, schwimmer.getZeit(1));
        assertEquals(List.of(), events);
    }

    @Test
    void eineZeitOhneEreignisWirdInnerhalbEinerMarkiertenAenderungGesetzt() {
        AtomicBoolean copyPossibleWhileSetting = new AtomicBoolean(true);
        ASchwimmer mocked = mock(ASchwimmer.class);
        doAnswer(_ -> {
            copyPossibleWhileSetting.set(session.copyWettkampf().isPresent());
            return null;
        }).when(mocked).setZeit(anyInt(), anyInt());

        zeiteingabe.setZeitWithoutEvent(mocked, 0, 6000);

        assertFalse(copyPossibleWhileSetting.get());
        assertTrue(session.copyWettkampf().isPresent());
    }

    @Test
    void gemeldetWirdErstNachDemEndeDerMarkierung() {
        zeiteingabe.setZeit(schwimmer, 0, 6000);

        assertEquals(List.of(true), copyPossibleWhenPublished);
    }

    @Test
    void auchNachEinemFehlerBeimSetzenIstDieMarkierungBeendet() {
        ASchwimmer mocked = mock(ASchwimmer.class);
        doAnswer(_ -> {
            throw new IllegalStateException("setZeit fails");
        }).when(mocked).setZeit(anyInt(), anyInt());

        try {
            zeiteingabe.setZeit(mocked, 0, 6000);
        } catch (IllegalStateException expected) {
            // the change is not published
        }

        assertTrue(session.copyWettkampf().isPresent());
        assertEquals(List.of(), events);
    }

    private static Teilnehmer schwimmerMitRekorden(int rekordA, int rekordB) {
        Disziplin[] disziplinen = { new Disziplin("A", rekordA, 50, 1), new Disziplin("B", rekordB, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        regelwerk.setAk(0, new Altersklasse("AK", new Disziplin[][] { disziplinen, disziplinen }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, new Strafen());
        Teilnehmer s = wk.createTeilnehmer("1", "Muster", "Max", 2010, true, "Musterstadt", 0, "");
        wk.addSchwimmer(s);
        return s;
    }

    @Test
    void eineZeitSchnellerAlsDerRekordMussBestaetigtWerden() {
        Teilnehmer s = schwimmerMitRekorden(3000, 6000);

        assertEquals(Zeitpruefung.SCHNELLER_ALS_REKORD, zeiteingabe.pruefeZeit(s, 1, 5999));
        assertEquals(Zeitpruefung.PLAUSIBEL, zeiteingabe.pruefeZeit(s, 1, 6000));
    }

    @Test
    void diePruefungSpeichertNichtsUndMeldetNichts() {
        Teilnehmer s = schwimmerMitRekorden(3000, 6000);

        zeiteingabe.pruefeZeit(s, 1, 5999);

        assertEquals(0, s.getZeit(1));
        assertEquals(List.of(), events);
    }

    @Test
    void eineZeitEinerRundeWirdAmRekordIhrerDisziplinGeprueft() {
        Teilnehmer s = schwimmerMitRekorden(3000, 6000);
        OWDisziplin<Teilnehmer> runde = new OWDisziplin<>(0, true, 1, 0);

        assertEquals(Zeitpruefung.SCHNELLER_ALS_REKORD, zeiteingabe.pruefeZeit(s, runde, 5999));
        assertEquals(Zeitpruefung.PLAUSIBEL, zeiteingabe.pruefeZeit(s, runde, 6000));
    }
}
