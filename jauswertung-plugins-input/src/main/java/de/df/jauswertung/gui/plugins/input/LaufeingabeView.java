package de.df.jauswertung.gui.plugins.input;

import java.util.List;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.laufliste.OWLauf;

interface LaufeingabeView {

    /** @return the index of the selected heat, -1 if none is selected */
    int getLauf();

    int getLaufanzahl();

    /** The time in hundredths, or the place when the competition is scored by places. */
    int getZeit(int bahn);

    void setAktiv(boolean aktiv);

    /** Builds the lanes anew. */
    void zeigeBahnen(int anzahl, boolean nachZeiten, String sortierung);

    /** @param gewaehlt the heat to select; below 0 nothing is selected explicitly */
    void zeigeLaeufe(List<String> namen, int gewaehlt);

    void zeigeLauf(String disziplin, String altersklasse);

    void zeigeBlaettern(boolean zurueck, boolean weiter);

    void zeigeBahn(int bahn, BahnEntry inhalt);

    void zeigeStrafe(int bahn, String strafe);

    void zeigeZeitlimit(int bahn, boolean ueberschritten);

    void zeigeAktionen(boolean zieleinlauf, boolean zielrichterentscheid);

    /** @return false if the user wants to correct the time */
    boolean bestaetigeZeit(ASchwimmer s, int zeit);

    void markiereZeit(int bahn);

    void fokussiere(int bahn);

    void meldeFehlendeZeiten();

    void oeffneZieleinlauf(Lauf<?> lauf);

    void oeffneZieleinlauf(OWLauf<?> lauf);

    void oeffneStrafen(ASchwimmer s, int disziplin);

    void oeffneStrafen(ASchwimmer s, String runde);

    void oeffneStrafpunkte(ASchwimmer s, int disziplin);

    void oeffneStrafpunkte(ASchwimmer s, String runde);

    void oeffneStrafcode(ASchwimmer s, int disziplin);

    void oeffneStrafcode(ASchwimmer s, String runde);

    /** The view goes to the next lane afterwards, or shows the Zieleinlauf at the last one. */
    void oeffneMittelzeit(ASchwimmer s, int disziplin, int bahn);
}
