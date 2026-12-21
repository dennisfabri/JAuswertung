package de.df.jauswertung.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.print.PageFormat;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.thoughtworks.xstream.security.ForbiddenClassException;

import de.df.jauswertung.io.exception.UnreadableFileContentException;
import de.df.jutils.print.PageSetting;

class XStreamAllowlistTest {

    @ParameterizedTest
    @ValueSource(strings = { "java.lang.ProcessBuilder", "java.util.PriorityQueue" })
    void classOutsideTheListIsRejected(String type) {
        UnreadableFileContentException e = assertThrows(UnreadableFileContentException.class, () -> lese(type));

        assertTrue(meldungen(e).anyMatch(m -> m.startsWith(ForbiddenClassException.class.getName())),
                () -> meldungen(e).toList().toString());
    }

    @Test
    void rejectedClassIsNamed() {
        UnreadableFileContentException e = assertThrows(UnreadableFileContentException.class,
                () -> lese("java.lang.ProcessBuilder"));

        assertTrue(meldungen(e).anyMatch(m -> m.contains("java.lang.ProcessBuilder")),
                () -> meldungen(e).toList().toString());
    }

    @ParameterizedTest
    @MethodSource("erlaubteWerte")
    void listedClassCanBeRead(Object wert) {
        Object gelesen = nachSpeichernUndLaden(wert);

        assertEquals(wert, gelesen);
        assertEquals(wert.getClass(), gelesen.getClass());
    }

    static Stream<Object> erlaubteWerte() {
        List<String> liste = List.of("a", "b");
        Map<String, Integer> tabelle = Map.of("a", 1);
        return Stream.of("Text", 1, 1.5, true, new Date(0), 1L, 1.5f, (short) 1, (byte) 1, 'c',
                new LinkedList<>(liste), new ArrayList<>(liste), new Vector<>(liste), new HashSet<>(liste),
                new LinkedHashSet<>(liste), new Hashtable<>(tabelle), new HashMap<>(tabelle),
                new LinkedHashMap<>(tabelle));
    }

    @Test
    void pageSettingsCanBeRead() {
        PageSetting[] einstellungen = { new PageSetting("Ergebnisse", new PageFormat()) };

        PageSetting[] gelesen = (PageSetting[]) nachSpeichernUndLaden(einstellungen);

        assertArrayEquals(texte(einstellungen), texte(gelesen));
    }

    private static String[] texte(PageSetting[] einstellungen) {
        return Stream.of(einstellungen).map(PageSetting::toString).toArray(String[]::new);
    }

    private static Object lese(String type) throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<" + type + "/>\n";
        return IOUtils.fromXML(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    private static Object nachSpeichernUndLaden(Object wert) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertTrue(OutputManager.speichereObject(out, wert));
        return InputManager.ladeObject(new ByteArrayInputStream(out.toByteArray()));
    }

    private static Stream<String> meldungen(Throwable t) {
        return Stream.iterate(t, c -> c != null, Throwable::getCause).map(Throwable::getMessage);
    }
}
