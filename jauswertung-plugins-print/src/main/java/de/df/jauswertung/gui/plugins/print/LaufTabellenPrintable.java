package de.df.jauswertung.gui.plugins.print;

import java.awt.Component;
import java.awt.Font;
import java.awt.print.Printable;

import javax.swing.JPanel;
import javax.swing.JTable;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jauswertung.gui.util.PrintManager;
import de.df.jutils.gui.jtable.JPrintTable;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.print.printables.ComponentListPrintable;

final class LaufTabellenPrintable {

    private LaufTabellenPrintable() {
    }

    static Printable aus(JTable[] tabellen) {
        return new ComponentListPrintable(EDTUtils.executeOnEDTwithReturn(() -> panels(tabellen)));
    }

    private static Component[] panels(JTable[] tabellen) {
        Font font = PrintManager.getFont();
        Component[] panels = new Component[tabellen.length];
        for (int x = 0; x < tabellen.length; x++) {
            tabellen[x].setFont(font);
            tabellen[x].getTableHeader().setFont(font);
            JPrintTable.initPrintableJTable(tabellen[x]);
            JPanel p = new JPanel(new FormLayout("fill:default:grow", "fill:default,0dlu,fill:default"));
            p.add(tabellen[x].getTableHeader(), CC.xy(1, 1));
            p.add(tabellen[x], CC.xy(1, 3));
            panels[x] = p;
        }
        return panels;
    }
}
