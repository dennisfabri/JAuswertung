package de.df.jauswertung.e2e;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.laufliste.OWDisziplin;
import de.df.jauswertung.daten.laufliste.OWLauf;
import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.io.InputManager;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.util.ergebnis.FormelILSFinals;
import de.df.jauswertung.util.ergebnis.FormelILSOutdoor;

/**
 * Competitions for the tests, written as files so the application opens them like a user does.
 *
 * <p>
 * All of them have the same swimmers, numbered in this order:
 * <ol>
 * <li>to 3: age group "AK Lang" with two disciplines, swimming both</li>
 * <li value="4">age group "AK Lang", swimming only the first discipline</li>
 * <li>age group "AK Kurz" with only one discipline</li>
 * </ol>
 * Without rounds there is one heat per discipline with swimmers 1 to 3 in lanes 1 to 3; lane 4 stays empty.
 */
final class Testwettkaempfe {

    /** Record of every discipline in hundredths; a faster time needs a confirmation. */
    static final int REKORD = 6000;
    static final int BAHNEN = 4;

    private Testwettkaempfe() {
    }

    /** DLRG scoring, times in hundredths. */
    static Path ohneLaeufe(Path directory) {
        EinzelWettkampf wk = competition(FormelDLRG2007.ID);
        heats(wk);
        return save(wk, directory.resolve("ohne-laeufe.wk"));
    }

    /** Scoring by places: the input is the place, not a time. */
    static Path platzierungen(Path directory) {
        EinzelWettkampf wk = competition(FormelILSOutdoor.ID);
        heats(wk);
        return save(wk, directory.resolve("platzierungen.wk"));
    }

    /**
     * Finals: the first discipline of "AK Lang" (male) has one round with one heat, swimmers 1 to 3 in lanes 1 to 3.
     */
    static Path mitLaeufen(Path directory) {
        EinzelWettkampf wk = competition(FormelILSFinals.ID);
        Lauf<Teilnehmer> lauf = wk.getLaufliste().add(Integer.MAX_VALUE);
        List<Teilnehmer> schwimmer = wk.getSchwimmer();
        for (int i = 0; i < 3; i++) {
            lauf.setSchwimmer(schwimmer.get(i), 0, i);
        }
        OWDisziplin<Teilnehmer> runde = wk.getLauflisteOW().addDisziplin(0, true, 0, 0);
        runde.laeufe.add(new OWLauf<>(wk, runde.getId(), lauf));
        return save(wk, directory.resolve("mit-laeufen.wk"));
    }

    /** The id under which the times of the only round of {@link #mitLaeufen} are stored. */
    static String rundenId() {
        return new OWDisziplin<Teilnehmer>(0, true, 0, 0).getId();
    }

    private static EinzelWettkampf competition(String formel) {
        Disziplin[] lang = { new Disziplin("50m Lang A", REKORD, 50, 1), new Disziplin("50m Lang B", REKORD, 50, 1) };
        Disziplin[] kurz = { new Disziplin("50m Kurz", REKORD, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(2, true, formel);
        regelwerk.setAk(0, new Altersklasse("AK Lang", new Disziplin[][] { lang, lang }, false));
        regelwerk.getAk(0).setDisciplineChoiceAllowed(true);
        regelwerk.setAk(1, new Altersklasse("AK Kurz", new Disziplin[][] { kurz, kurz }, false));
        EinzelWettkampf wk = new EinzelWettkampf(regelwerk, InputManager.ladeStrafen("default", true));
        wk.setProperty(PropertyConstants.HEATS_LANES, BAHNEN);
        for (int i = 1; i <= 5; i++) {
            Teilnehmer s = wk.createTeilnehmer("S" + i, "Schwimmer" + i, "Vorname", 2010, true, "Gliederung" + i,
                    i == 5 ? 1 : 0, "");
            wk.addSchwimmer(s);
            s.setDisciplineChoice(switch (i) {
                case 4 -> new boolean[] { true, false };
                case 5 -> new boolean[] { true };
                default -> new boolean[] { true, true };
            });
            if (s.getStartnummer() != i) {
                throw new IllegalStateException("Swimmer " + i + " got start number " + s.getStartnummer());
            }
        }
        return wk;
    }

    private static void heats(EinzelWettkampf wk) {
        List<Teilnehmer> schwimmer = wk.getSchwimmer();
        for (int disziplin = 0; disziplin < 2; disziplin++) {
            Lauf<Teilnehmer> lauf = wk.getLaufliste().add(Integer.MAX_VALUE);
            for (int i = 0; i < 3; i++) {
                lauf.setSchwimmer(schwimmer.get(i), disziplin, i);
            }
        }
    }

    private static Path save(EinzelWettkampf wk, Path file) {
        if (!OutputManager.speichereWettkampf(file.toString(), wk)) {
            throw new IllegalStateException("Could not write " + file);
        }
        return file;
    }

    /**
     * An Ares result file with one heat; times are in milliseconds per lane (lane 1 first), 0 for no time.
     */
    static Path aresDatei(Path file, int event, int heat, long... zeiten) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("event;round;heat;lap;lane;idStatus;rank;time;result;mod;btime");
        for (int lane = 1; lane <= zeiten.length; lane++) {
            lines.add(event + ";0;" + (heat - 1) + ";50;" + lane + ";0;" + lane + ";" + zeiten[lane - 1] + ";\"\";\" \";0");
        }
        Files.write(file, lines, Charset.forName("windows-1252"));
        return file;
    }
}
