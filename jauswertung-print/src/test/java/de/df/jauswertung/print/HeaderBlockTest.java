package de.df.jauswertung.print;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.df.jauswertung.daten.regelwerk.Altersklasse;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.util.ergebnis.FormelDLRG2007;
import de.df.jauswertung.gui.util.I18n;
import de.df.jutils.print.blocks.PlacedText;
import de.df.jutils.util.StringTools;

class HeaderBlockTest {

    private static final FontMetrics METRICS = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics()
            .getFontMetrics(new Font(Font.SANS_SERIF, Font.PLAIN, 10));

    private static String number(int n) {
        return I18n.get("DisciplineNumber", n);
    }

    private static String description(Disziplin d) {
        return I18n.get("DisciplineDescription", d.getName(), StringTools.zeitString(d.getRec()), d.getRec());
    }

    private static List<String> texts(de.df.jutils.print.blocks.TextGridBlock block) {
        return block.layout(METRICS, 500).stream().map(PlacedText::text).toList();
    }

    @Test
    void theAgeGroupIsFollowedByTheDisciplinesInTwoColumns() {
        Disziplin[] d = { new Disziplin("A", 6000, 50, 1), new Disziplin("B", 7000, 50, 1),
                new Disziplin("C", 8000, 50, 1), new Disziplin("D", 9000, 50, 1), new Disziplin("E", 10000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, true, FormelDLRG2007.ID);
        Altersklasse ak = new Altersklasse("AK 12", new Disziplin[][] { d, d }, false);
        regelwerk.setAk(0, ak);

        List<String> texts = texts(PrintUtils.createHeaderBlock(regelwerk, ak, false, false, true));

        assertEquals(List.of("AK 12 " + I18n.geschlechtToString(regelwerk, false),
                number(1) + "    ", description(d[0]) + "  ", "    " + number(4) + "    ", description(d[3]),
                number(2) + "    ", description(d[1]) + "  ", "    " + number(5) + "    ", description(d[4]),
                number(3) + "    ", description(d[2]) + "  "), texts);
    }

    @Test
    void theReducedViewOfASingleDisciplineShowsOnlyItsName() {
        Disziplin[] d = { new Disziplin("Medley Relay", 6000, 50, 1) };
        Regelwerk regelwerk = new Regelwerk(1, false, FormelDLRG2007.ID);
        Altersklasse ak = new Altersklasse("Youth", new Disziplin[][] { d, d }, false);
        regelwerk.setAk(0, ak);

        List<String> texts = texts(PrintUtils.createHeaderBlock(regelwerk, ak, false, true, false));

        assertEquals(List.of("Medley Relay"), texts);
    }
}
