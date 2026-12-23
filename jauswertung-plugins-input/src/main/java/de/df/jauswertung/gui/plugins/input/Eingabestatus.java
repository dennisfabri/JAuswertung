package de.df.jauswertung.gui.plugins.input;

/** Which problems at least one row of the time input has. */
record Eingabestatus(boolean zeiten, boolean startnummern, boolean disziplinen, boolean teilnahme) {

    boolean fehlerfrei() {
        return !zeiten && !startnummern && !disziplinen && !teilnahme;
    }
}
