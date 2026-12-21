package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Strafarten;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jutils.util.NullFeedback;

class JSONExporterTest {

    private final JSONExporter exporter = new JSONExporter();

    @Test
    void zeitenBehaltenIhrFormat() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        assertTrue(exporter.zeiten(out, wettkampf(), new NullFeedback()));

        assertEquals("""
                {
                  "name" : "Bezirksmeisterschaften",
                  "acronym" : "",
                  "lengthOfCourse" : "",
                  "date" : "01.01.2026",
                  "events" : [ {
                    "agegroup" : "AK Offen",
                    "competitorType" : "Individual",
                    "sex" : "w",
                    "discipline" : "200m Hindernisschwimmen",
                    "round" : 0,
                    "isFinal" : true,
                    "valueType" : "TimeInMillis",
                    "times" : [ {
                      "competitorId" : "id-1",
                      "startnumber" : "1",
                      "name" : "Müller, Änne",
                      "organization" : "Musterhausen",
                      "nationality" : "DE",
                      "value" : 123450,
                      "penalties" : [ {
                        "name" : "S1",
                        "type" : "Points",
                        "points" : 50
                      } ],
                      "swimmer" : [ {
                        "competitorId" : "id-1",
                        "startnumber" : "1",
                        "firstName" : "Änne",
                        "lastName" : "Müller",
                        "sex" : "w",
                        "yearOfBirth" : 2000
                      } ],
                      "start" : null
                    } ]
                  } ]
                }""", out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }

    @Test
    void meldetFehlerBeimSchreiben() {
        OutputStream voll = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("Datenträger voll");
            }
        };

        assertFalse(exporter.zeiten(voll, wettkampf(), new NullFeedback()));
    }

    private static EinzelWettkampf wettkampf() {
        EinzelWettkampf wk = new EinzelWettkampf(InputManager.ladeAKs("src/test/resources/rulebooks/DLRG 2023.rwe"),
                new Strafen());
        wk.setProperty(PropertyConstants.NAME, "Bezirksmeisterschaften");
        wk.setProperty(PropertyConstants.DATE, "01.01.2026");
        Teilnehmer t = wk.createTeilnehmer("id-1", "Müller", "Änne", 2000, false, "Musterhausen", 4, "");
        wk.addSchwimmer(t);
        for (int x = 0; x < t.getAK().getDiszAnzahl(); x++) {
            t.setDisciplineChoice(x, x == 0);
        }
        t.setZeit(0, 12345);
        t.addStrafe(0, new Strafe("Strafe", "S1", Strafarten.STRAFPUNKTE, 50));
        return wk;
    }
}
