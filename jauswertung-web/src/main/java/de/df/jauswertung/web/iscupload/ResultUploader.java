package de.df.jauswertung.web.iscupload;
import lombok.extern.slf4j.Slf4j;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import de.df.jauswertung.web.uploadstatus.UploadFailure;
import de.df.jauswertung.web.uploadstatus.UploadHistory;
import de.df.jauswertung.web.uploadstatus.UploadStatus;

@Slf4j
public class ResultUploader {

    private static final String URL = "https://dlrg.net/service.php?doc=apps/liveergebnisse&modus=upload&edvnummer={edvnummer}&wkid={wkid}&auth={authkey}";

    private final ISCUploadCredentialRepository authKeys;
    private final IExporter exporter;
    private final SimpleHttpClient httpClient;
    private final UploadHistory history = new UploadHistory();

    private String lastUpload = "";

    private volatile boolean isActive = false;
    private volatile int uploadedRevision = 0;
    private final AtomicInteger revision = new AtomicInteger(1);

    public ResultUploader() {
        this(new CSVResultExporter(), new ISCUploadCredentialRepository(), new SimpleHttpClient());
    }

    public ResultUploader(IExporter exporter, ISCUploadCredentialRepository authKeys, SimpleHttpClient httpClient) {
        this.exporter = exporter;
        this.authKeys = authKeys;
        this.httpClient = httpClient;
    }

    public int getRevision() {
        return revision.get();
    }

    /**
     * @param wk       a copy of the competition
     * @param revision the revision read before the copy was made, so that a later change is uploaded next time
     */
    public void uploadResultsToISC(AWettkampf<?> wk, int revision) {
        if (!isActive) {
            return;
        }

        if (uploadedRevision == revision) {
            log.debug("Upload - not dirty");
            return;
        }

        try {
            if (wk == null) {
                log.debug("Upload - no competition");
                return;
            }

            String edvNumber = wk.getStringProperty(PropertyConstants.ISC_RESULT_UPLOAD_EDVNUMBER);
            String competitionId = wk.getStringProperty(PropertyConstants.ISC_RESULT_UPLOAD_COMPETITION_ID);

            if (edvNumber == null || edvNumber.trim().length() < 5) {
                log.debug("Upload - edvNumber not configured");
                return;
            }
            if (competitionId == null || competitionId.trim().isEmpty()) {
                log.debug("Upload - competitionId not configured");
                return;
            }
            String authkey = authKeys.getCredentials(edvNumber, competitionId);
            if (authkey == null || authkey.trim().length() < 5) {
                log.debug("Upload - authkey not configured");
                return;
            }

            String url = URL.replace("{edvnummer}", edvNumber).replace("{wkid}", competitionId).replace("{authkey}",
                    authkey);

            if (!exporter.canExport(wk)) {
                log.debug("Upload - No Data available");
                return;
            }

            String resultsAsCsv = new String(exporter.export(wk).getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
            if (resultsAsCsv == null || resultsAsCsv.isEmpty()) {
                log.debug("Upload - Export not generated");
                return;
            }

            if (lastUpload.equals(resultsAsCsv)) {
                log.debug("Upload - No changes detected");
                uploadedRevision = revision;
                return;
            }
            upload(url, resultsAsCsv, revision);
        } catch (Exception ex) {
            log.warn("Upload to ISC failed.", ex);
            history.recordFailure(UploadFailure.preparation());
        }
    }

    private void upload(String url, String resultsAsCsv, int revision) {
        int statusCode;
        try {
            statusCode = httpClient.put(url, resultsAsCsv);
        } catch (IOException ex) {
            log.warn("Upload to ISC failed.", ex);
            history.recordFailure(UploadFailure.connection());
            return;
        }
        if (statusCode < 200 || statusCode >= 300) {
            log.warn("Upload to ISC rejected with response code {}.", statusCode);
            history.recordFailure(UploadFailure.httpStatus(statusCode));
            return;
        }
        lastUpload = resultsAsCsv;
        uploadedRevision = revision;
        history.recordSuccess();
    }

    public UploadStatus getUploadStatus() {
        return history.getStatus();
    }

    public void setDirtyFlag() {
        revision.incrementAndGet();
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
        history.clear();
    }
}
