package de.df.jauswertung.gui.plugins.check;

import de.df.jauswertung.util.valueobjects.TimeStatus;

/**
 * A row of the check list of times as it is shown. A row is not {@code bearbeitbar} when the swimmer no longer swims
 * the discipline; its time, penalty and record are empty then.
 */
record ZeitenPrueflisteEntry(String startnummer, String name, String gliederung, String altersklasse,
        boolean bearbeitbar, String disziplin, TimeStatus status, int zeit, String strafe, String rekord) {
}
