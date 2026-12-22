package de.df.jauswertung.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitgliedermeldung;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.veranstaltung.Veranstaltung;
import de.df.jauswertung.io.exception.FileLoadException;

class FileLoadErrorTextTest {

    static Stream<Arguments> texte() {
        return Stream.of(
                Arguments.of("Die Datei existiert nicht.", FileLoadException.notFound("a", null)),
                Arguments.of("Sie haben keine Berechtigung, die Datei zu lesen.", FileLoadException.noAccess("a", null)),
                Arguments.of("Die Datei ist bereits in JAuswertung geöffnet.", FileLoadException.alreadyOpen("a")),
                Arguments.of("Die Datei kann nicht für die Bearbeitung gesperrt werden. Bitte prüfen Sie, "
                        + "ob das temporäre Verzeichnis beschreibbar ist.", FileLoadException.notLockable("a")),
                Arguments.of("Die Datei ist beschädigt oder stammt aus einer nicht unterstützten Version.",
                        FileLoadException.unreadable("a", null)),
                Arguments.of("Die Datei enthält keinen Wettkampf.", FileLoadException.wrongContent("a", AWettkampf.class)),
                Arguments.of("Die Datei enthält keine Mannschaftsmitglieder.",
                        FileLoadException.wrongContent("a", Mannschaftsmitgliedermeldung.class)),
                Arguments.of("Die Datei enthält keine Veranstaltung.",
                        FileLoadException.wrongContent("a", Veranstaltung.class)),
                Arguments.of("Die Datei enthält keine Kampfrichter.",
                        FileLoadException.wrongContent("a", KampfrichterVerwaltung.class)),
                Arguments.of("Die Datei enthält kein Regelwerk.", FileLoadException.wrongContent("a", Regelwerk.class)));
    }

    @ParameterizedTest
    @MethodSource("texte")
    void jederGrundHatSeinenText(String text, FileLoadException e) {
        assertEquals(text, FileLoadErrorText.describe(e));
    }
}
