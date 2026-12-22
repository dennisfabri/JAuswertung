package de.df.jauswertung.core.zeiteingabe;

/**
 * Outcome of {@link Zeiteingabe#pruefeZeit}: whether a time can be stored as it is or needs the user's confirmation.
 */
public enum Zeitpruefung {
    PLAUSIBEL,
    SCHNELLER_ALS_REKORD
}
