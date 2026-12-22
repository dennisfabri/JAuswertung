package de.df.jauswertung.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

class PrintManagerTest {

    @Test
    void findetEineInstallierteStandardschrift() {
        assertNotNull(PrintManager.getDefaultFont());
    }

    @ParameterizedTest
    @CsvSource({
            "DLRG Univers 55 Roman, DLRG-Jugend Sans;DLRG-Jugend Text;DLRG Univers 55 Roman",
            "DLRG-Jugend Sans, Liberation Sans;DLRG-Jugend Text;DLRG-Jugend Sans",
            "DLRG-Jugend Text, Arial;Liberation Sans;DLRG-Jugend Text",
            "Liberation Sans, Arial;DejaVu Sans;Liberation Sans" })
    void bevorzugtDieDlrgSchriften(String erwartet, String installiert) {
        Font schrift = standardschrift(installiert.split(";"));

        assertEquals(new Font(erwartet, Font.PLAIN, 10), schrift);
    }

    @Test
    void liefertKeineSchriftWennKeineBekannteInstalliertIst() {
        assertNull(standardschrift("Unbekannt"));
    }

    private static Font standardschrift(String... installiert) {
        Font[] schriften = Stream.of(installiert).map(InstallierteSchrift::new).toArray(Font[]::new);
        PrintManager.getFont();
        GraphicsEnvironment umgebung = mock(GraphicsEnvironment.class);
        when(umgebung.getAllFonts()).thenReturn(schriften);
        try (MockedStatic<GraphicsEnvironment> statisch = mockStatic(GraphicsEnvironment.class)) {
            statisch.when(GraphicsEnvironment::getLocalGraphicsEnvironment).thenReturn(umgebung);
            return PrintManager.getDefaultFont();
        }
    }

    private static final class InstallierteSchrift extends Font {

        InstallierteSchrift(String name) {
            super(name, PLAIN, 1);
        }

        @Override
        public String getFontName() {
            return name;
        }
    }
}
