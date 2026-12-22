package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.VollstaendigesModell;
import de.df.jauswertung.io.exception.FileLoadException;

/**
 * XStream checks its allowlist only when reading, so a model field of a type outside it saves without complaint and
 * gives a file that does not open.
 */
class VollstaendigesModellSpeichernTest {

    private static final Pattern LAST_CHANGE = Pattern
            .compile("\\s*<entry>\\s*<string>" + PropertyConstants.LAST_CHANGE + "</string>\\s*<date>[^<]*</date>\\s*</entry>");

    @TempDir
    Path verzeichnis;

    static Stream<Arguments> wettkaempfe() {
        return Stream.of(Arguments.of("Einzel", (Supplier<AWettkampf<?>>) VollstaendigesModell::einzel),
                Arguments.of("Mannschaft", (Supplier<AWettkampf<?>>) VollstaendigesModell::mannschaft));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wettkaempfe")
    void gespeichertesModellLaedtUnveraendert(String name, Supplier<AWettkampf<?>> wettkampf)
            throws FileLoadException, IOException {
        AWettkampf<?> wk = wettkampf.get();
        String datei = verzeichnis.resolve(name + ".wk").toString();

        assertTrue(OutputManager.speichereWettkampf(datei, wk));
        AWettkampf<?> geladen = InputManager.oeffneWettkampf(datei);

        assertEquals(xml(wk), xml(geladen));
    }

    /**
     * Without {@code LastChange}: saving and loading a competition with a logo stamps it, see
     * {@code docs/issues/last-change-stamped-by-logo.md}.
     */
    private static String xml(Object o) throws IOException {
        StringWriter xml = new StringWriter();
        IOUtils.toXML(o, xml);
        return LAST_CHANGE.matcher(xml.toString()).replaceAll("");
    }
}
