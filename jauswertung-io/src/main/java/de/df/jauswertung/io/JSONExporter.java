package de.df.jauswertung.io;

import java.io.OutputStream;
import lombok.extern.slf4j.Slf4j;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.timesextractor.model.JAuswertungCompetition;
import de.df.jauswertung.timesextractor.TimesExtractor;
import de.df.jutils.util.Feedback;

@Slf4j
public class JSONExporter extends EmptyExporter {

    private final ObjectMapper objectMapper = JsonMapper.builderWithJackson2Defaults()
            .enable(SerializationFeature.INDENT_OUTPUT).build();

    @Override
    public String getName() {
        return "JSON";
    }

    @Override
    public boolean isSupported(ImportExportTypes type) {
        switch (type) {
        case TIMES:
            return true;
        default:
            return false;
        }
    }

    @Override
    public String[] getSuffixes() {
        return new String[] { "json" };
    }

    @Override
    public <T extends ASchwimmer> boolean zeiten(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        JAuswertungCompetition competition = new TimesExtractor().getZeiten(wk);
        try {
            objectMapper.writeValue(name, competition);
            return true;
        } catch (JacksonException ex) {
            log.debug("Could not write the times as JSON", ex);
            return false;
        } catch (RuntimeException ex) {
            log.debug("Unexpected error while writing the times as JSON", ex);
            return false;
        }
    }
}
