package de.df.jauswertung.gui.plugins.print;

import javax.swing.JPanel;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jutils.plugin.UpdateEvent;

public interface Printer {
    JPanel getPanel();

    String getName();

    <T extends ASchwimmer> void dataUpdated(UpdateEvent due, AWettkampf<T> wk, AWettkampf<T> filteredwk);
}
