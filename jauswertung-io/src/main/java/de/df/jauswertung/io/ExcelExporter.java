package de.df.jauswertung.io;

import java.io.IOException;
import java.io.OutputStream;

import de.df.jutils.gui.jtable.ExtendedTableModel;

/**
 * Diese Klasse sorgt fuer den Export der Ergebnisse in Excel-Dateien
 */
public class ExcelExporter extends ASpreadsheetExporter {

    @Override
    protected void write(OutputStream name, ExtendedTableModel[] tms, int groupsize, int repeatrows, int repeatcols,
            String competition)
            throws IOException {
        ExcelWriter.write(name, tms, groupsize, repeatrows, repeatcols, competition);
    }

    @Override
    protected void write(OutputStream name, ExtendedTableModel[][] tms, int groupsize, Integer[] repeatrows,
            Integer[] repeatcols,
            String[] titles, String competition) throws IOException {
        ExcelWriter.write(name, tms, groupsize, repeatrows, repeatcols, titles, competition);
    }

    @Override
    public String getName() {
        return "Microsoft Excel";
    }

    @Override
    public String[] getSuffixes() {
        return new String[] { "xlsx" };
    }
}