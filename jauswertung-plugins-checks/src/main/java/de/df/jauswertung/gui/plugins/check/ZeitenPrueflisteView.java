package de.df.jauswertung.gui.plugins.check;

import java.util.List;

import de.df.jauswertung.daten.ASchwimmer;

interface ZeitenPrueflisteView {

    /** An empty list of rows switches the view off. */
    void zeige(int disziplinen, List<List<ZeitenPrueflisteEntry>> zeilen, boolean mitStrafen);

    void zeigeStrafe(int disziplin, int index, String strafe);

    /** @return false if the user wants to correct the time */
    boolean bestaetigeZeit(ASchwimmer s, int zeit);

    void markiereZeit(int disziplin, int index);

    /** Opens the editor for the swimmer and returns when it is closed. */
    void bearbeite(ASchwimmer s);

    void vergebeStrafe(ASchwimmer s, int disziplin);
}
