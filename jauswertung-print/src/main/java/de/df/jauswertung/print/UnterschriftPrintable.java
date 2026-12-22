package de.df.jauswertung.print;

import java.awt.print.Printable;

import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.gui.util.PrintManager;
import de.df.jutils.print.blocks.SignatureLineBlock;
import de.df.jutils.print.printables.ExtendedHeaderFooterPrintable;

public class UnterschriftPrintable extends ExtendedHeaderFooterPrintable {

    public UnterschriftPrintable(Printable p) {
        this(p, null);
    }

    public UnterschriftPrintable(Printable p, Aushangzeiten zeiten) {
        super(p, null, getFooter(zeiten));
    }

    private static SignatureLineBlock getFooter(Aushangzeiten zeiten) {
        SignatureLineBlock footer = new SignatureLineBlock(PrintManager.getFont(), 4)
                .addField(I18n.get("Wettkampfleiter"), 2)
                .addField(I18n.get("Protocol"), 2)
                .addField(I18n.get("Schiedsgericht"), 2);
        if (zeiten == null) {
            return footer.addField(I18n.get("Aushang"), 1).addField(I18n.get("EndeDerEinspruchsfrist"), 1);
        }
        return footer.addField(I18n.get("Aushang"), 1, zeiten.aushangText())
                .addField(I18n.get("EndeDerEinspruchsfrist"), 1, zeiten.endeDerEinspruchsfristText());
    }
}
