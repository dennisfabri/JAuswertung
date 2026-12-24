package de.df.jauswertung.core.zeiteingabe;

/**
 * Result of {@link ZeiteingabeService#pruefeZeit}: whether a time can be stored as it is or needs the user's
 * confirmation.
 */
public enum ZeitpruefungResult {
    PLAUSIBEL,
    SCHNELLER_ALS_REKORD
}
