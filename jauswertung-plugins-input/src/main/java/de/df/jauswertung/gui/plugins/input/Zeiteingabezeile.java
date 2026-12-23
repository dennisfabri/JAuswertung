package de.df.jauswertung.gui.plugins.input;

/**
 * A row of the time input as it is shown. A {@code zeit} of 0 leaves the input empty. A {@code strafe} of
 * {@code null} keeps the penalty text and the penalty button as they are; {@code strafeAktiv} is ignored then.
 */
record Zeiteingabezeile(String name, boolean doppelt, String gliederung, String altersklasse, String disziplin,
        int zeit, boolean eingabeAktiv, String strafe, boolean strafeAktiv) {
}
