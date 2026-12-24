package de.df.jauswertung.gui.plugins.input;

/**
 * What a lane of the heat input shows.
 *
 * @param zeit the stored time or place; 0 leaves the input empty
 * @param zeitlimit whether the warning about the time limit is shown; null keeps the warning as it is
 */
record BahnEntry(String name, String gliederung, String altersklasse, String startnummer, int zeit, boolean aktiv,
        String strafe, Boolean zeitlimit) {

    static BahnEntry leer(Boolean zeitlimit) {
        return new BahnEntry("", "", "", "", 0, false, "", zeitlimit);
    }
}
