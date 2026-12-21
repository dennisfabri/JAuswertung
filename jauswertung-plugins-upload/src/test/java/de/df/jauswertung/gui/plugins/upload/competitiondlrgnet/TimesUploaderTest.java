package de.df.jauswertung.gui.plugins.upload.competitiondlrgnet;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import de.df.jauswertung.timesextractor.model.JAuswertungCompetition;
import de.df.jauswertung.timesextractor.model.JAuswertungCompetitorType;
import de.df.jauswertung.timesextractor.model.JAuswertungEntry;
import de.df.jauswertung.timesextractor.model.JAuswertungPenalty;
import de.df.jauswertung.timesextractor.model.JAuswertungPenaltyType;
import de.df.jauswertung.timesextractor.model.JAuswertungStart;
import de.df.jauswertung.timesextractor.model.JAuswertungSwimmer;
import de.df.jauswertung.timesextractor.model.JAuswertungValueTypes;
import de.df.jauswertung.web.uploadstatus.UploadFailure;
import de.df.jauswertung.web.uploadstatus.UploadState;
import de.df.jauswertung.web.uploadstatus.UploadStatus;

class TimesUploaderTest {

    private HttpServer server;
    private volatile int responseCode = 200;
    private volatile String requestBody;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseCode, -1);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private TimesUploader createUploader(int port) {
        TimesUploader uploader = new TimesUploader("http://localhost:" + port);
        uploader.setActive(true);
        return uploader;
    }

    private TimesUploader createUploader() {
        return createUploader(server.getAddress().getPort());
    }

    @Test
    void successfulUploadIsRecorded() {
        TimesUploader uploader = createUploader();

        uploader.uploadJson("id", 1, new JAuswertungCompetition());

        assertEquals(new UploadStatus(UploadState.OK, 0, 1, null), uploader.getUploadStatus());
    }

    @Test
    void uploadedResultsKeepTheirFormat() {
        JAuswertungCompetition competition = new JAuswertungCompetition("Bezirksmeisterschaften", null, "50", "01.01.2026");
        competition.addTime("AK Offen", JAuswertungCompetitorType.Individual, "w", "100m Retten", 1, true,
                JAuswertungValueTypes.TimeInMillis,
                new JAuswertungEntry("id-1", "12", "Müller, Änne", "Musterhausen", null, 61230,
                        new JAuswertungPenalty[] { new JAuswertungPenalty("S1", JAuswertungPenaltyType.Points, 50) },
                        new JAuswertungSwimmer[] { new JAuswertungSwimmer("id-1", "12", "Änne", "Müller", "w", 2000) },
                        new JAuswertungStart("3a", 4)));
        competition.addTime("AK Offen", JAuswertungCompetitorType.Team, "m", "4*50m", 0, false,
                JAuswertungValueTypes.Rank,
                new JAuswertungEntry(null, "13", "Team", "Musterhausen", "AT", 2, new JAuswertungPenalty[0],
                        new JAuswertungSwimmer[0], null));

        createUploader().uploadJson("id", 1, competition);

        assertEquals(
                "{\"name\":\"Bezirksmeisterschaften\",\"acronym\":null,\"lengthOfCourse\":\"50\",\"date\":\"01.01.2026\",\"events\":["
                        + "{\"agegroup\":\"AK Offen\",\"competitorType\":\"Individual\",\"sex\":\"w\",\"discipline\":\"100m Retten\",\"round\":1,\"isFinal\":true,\"valueType\":\"TimeInMillis\",\"times\":["
                        + "{\"competitorId\":\"id-1\",\"startnumber\":\"12\",\"name\":\"Müller, Änne\",\"organization\":\"Musterhausen\",\"nationality\":\"DE\",\"value\":61230"
                        + ",\"penalties\":[{\"name\":\"S1\",\"type\":\"Points\",\"points\":50}],\"swimmer\":[{\"competitorId\":\"id-1\",\"startnumber\":\"12\",\"firstName\":\"Änne\",\"lastName\":\"Müller\",\"sex\":\"w\",\"yearOfBirth\":2000}],\"start\":{\"heat\":\"3a\",\"lane\":4}}]},"
                        + "{\"agegroup\":\"AK Offen\",\"competitorType\":\"Team\",\"sex\":\"m\",\"discipline\":\"4*50m\",\"round\":0,\"isFinal\":false,\"valueType\":\"Rank\",\"times\":["
                        + "{\"competitorId\":\"\",\"startnumber\":\"13\",\"name\":\"Team\",\"organization\":\"Musterhausen\",\"nationality\":\"AT\",\"value\":2"
                        + ",\"penalties\":[],\"swimmer\":[],\"start\":null}]}]}",
                requestBody);
    }

    @Test
    void rejectedUploadIsRecordedWithStatusCode() {
        responseCode = 500;
        TimesUploader uploader = createUploader();

        uploader.uploadJson("id", 1, new JAuswertungCompetition());

        assertEquals(new UploadStatus(UploadState.WARNING, 1, 1, UploadFailure.httpStatus(500)),
                uploader.getUploadStatus());
    }

    @Test
    void unreachableServerIsRecorded() throws IOException {
        int unusedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            unusedPort = socket.getLocalPort();
        }
        TimesUploader uploader = createUploader(unusedPort);

        uploader.uploadJson("id", 1, new JAuswertungCompetition());

        assertEquals(new UploadStatus(UploadState.WARNING, 1, 1, UploadFailure.connection()),
                uploader.getUploadStatus());
    }

    @Test
    void unchangedResultsAreNotUploadedAgain() {
        TimesUploader uploader = createUploader();

        uploader.uploadJson("id", 1, new JAuswertungCompetition());
        uploader.uploadJson("id", 1, new JAuswertungCompetition());

        assertEquals(1, uploader.getUploadStatus().attempts());
    }

    @Test
    void failedUploadIsRetriedWithoutChanges() {
        responseCode = 500;
        TimesUploader uploader = createUploader();

        uploader.uploadJson("id", 1, new JAuswertungCompetition());
        uploader.uploadJson("id", 1, new JAuswertungCompetition());
        uploader.uploadJson("id", 1, new JAuswertungCompetition());

        assertEquals(UploadState.ERROR, uploader.getUploadStatus().state());
    }
}
