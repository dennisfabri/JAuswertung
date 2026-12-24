package de.df.jauswertung.gui.plugins.input;

import de.df.jauswertung.daten.ASchwimmer;

interface ZeiteingabeView {

    int getZeilenanzahl();

    String getStartnummerText(int zeile);

    boolean isStartnummerGueltig(int zeile);

    int getStartnummer(int zeile);

    boolean isZeitGueltig(int zeile);

    /** The time in hundredths, or the place when the competition is scored by places. */
    int getZeit(int zeile);

    void setAktiv(boolean aktiv);

    void zeigeDisziplinen(int anzahl, int gewaehlt);

    /** Keeps the existing rows with their input and adds or removes rows at the end. */
    void zeigeZeilen(int anzahl, boolean nachZeiten);

    void zeigeZeile(int zeile, ZeiteingabeEntry inhalt, boolean mitEingabe);

    void zeigeStatus(ZeiteingabeStatus status);

    /** @return false if the user wants to correct the time */
    boolean bestaetigeZeit(ASchwimmer s, int zeit);

    void markiereZeit(int zeile);

    void oeffneStrafen(ASchwimmer s, int disziplin);

    void oeffneStrafpunkte(ASchwimmer s, int disziplin);

    void oeffneStrafcode(ASchwimmer s, int disziplin);

    void oeffneMittelzeit(ASchwimmer s, int disziplin);
}
