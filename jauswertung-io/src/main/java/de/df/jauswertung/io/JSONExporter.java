package de.df.jauswertung.io;

import java.io.IOException;
import java.io.OutputStream;
import lombok.extern.slf4j.Slf4j;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.timesextractor.model.JAuswertungCompetition;
import de.df.jauswertung.timesextractor.TimesExtractor;
import de.df.jutils.util.Feedback;

@Slf4j
public class JSONExporter extends EmptyExporter {

    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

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
        } catch (IOException ex) {
            log.debug("Could not write the times as JSON", ex);
            return false;
        } catch (RuntimeException ex) {
            log.debug("Unexpected error while writing the times as JSON", ex);
            return false;
        }
    }
}
