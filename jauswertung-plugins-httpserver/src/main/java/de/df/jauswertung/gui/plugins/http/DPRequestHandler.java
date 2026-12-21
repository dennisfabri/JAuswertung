package de.df.jauswertung.gui.plugins.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.MethodNotSupportedException;
import org.apache.hc.core5.http.io.HttpRequestHandler;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.protocol.HttpContext;

import de.df.jauswertung.gui.util.I18n;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class DPRequestHandler implements HttpRequestHandler {

    private static final ContentType HTML = ContentType.TEXT_HTML.withCharset(StandardCharsets.UTF_8);

    private final DataProvider dp;

    public DPRequestHandler(DataProvider dp) {
        this.dp = dp;
    }

    @Override
    public void handle(ClassicHttpRequest request, ClassicHttpResponse response, HttpContext context)
            throws HttpException, IOException {
        String method = request.getMethod().toUpperCase(Locale.ENGLISH);
        if (!(method.equals("GET") || method.equals("POST"))) {
            throw new MethodNotSupportedException(method + " method not supported");
        }
        String target = request.getRequestUri();

        try {
            DataProducer producer = new DataProducer(dp, target);
            byte[] data = producer.writeTo();
            response.setCode(HttpStatus.SC_OK);
            response.setEntity(new ByteArrayEntity(data, producer.getContentType()));
        } catch (InterruptedIOException e) {
            throw e;
        } catch (SeiteNichtGefundenException e) {
            log.debug("Unknown URL: {}", target);
            sendeMeldung(response, HttpStatus.SC_NOT_FOUND, I18n.get("HttpServer.PageNotFound"));
        } catch (BereitsProtokollierterFehlerException e) {
            log.error("Could not create {}: {}", target, e.getMessage());
            sendeFehler(response);
        } catch (IOException | RuntimeException e) {
            log.error("Could not create {}", target, e);
            sendeFehler(response);
        }
    }

    private static void sendeFehler(ClassicHttpResponse response) {
        sendeMeldung(response, HttpStatus.SC_INTERNAL_SERVER_ERROR, I18n.get("HttpServer.PageFailed"));
    }

    private static void sendeMeldung(ClassicHttpResponse response, int status, String meldung) {
        response.setCode(status);
        response.setEntity(new StringEntity("<html lang=\"de\"><body><h1>" + meldung + "</h1></body></html>", HTML));
    }

}
