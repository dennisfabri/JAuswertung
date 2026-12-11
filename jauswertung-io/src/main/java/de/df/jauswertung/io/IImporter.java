package de.df.jauswertung.io;

import java.io.IOException;
import java.io.InputStream;
import java.util.Hashtable;
import java.util.LinkedList;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.io.model.StartersImportDto;
import de.df.jauswertung.io.model.TeamMembersImportDto;
import de.df.jauswertung.io.value.ZWStartnummer;
import de.df.jutils.util.Feedback;

public interface IImporter {
    <T extends ASchwimmer> LinkedList<T> registration(InputStream name, AWettkampf<T> wk, Feedback fb, String filename)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> LinkedList<T> registrationUpdate(InputStream name, AWettkampf<T> wk, Feedback fb,
                                                            String filename)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> TeamMembersImportDto teammembers(InputStream name, AWettkampf<T> wk, Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> Hashtable<ZWStartnummer, Double> zusatzwertungResults(InputStream name, AWettkampf<T> wk,
                                                                                 Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> AWettkampf<T> heats(InputStream name, AWettkampf<T> wk, Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> AWettkampf<T> results(InputStream name, AWettkampf<T> wk, Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> AWettkampf<T> heattimes(InputStream name, AWettkampf<T> wk, Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> KampfrichterVerwaltung referees(InputStream name, AWettkampf<T> wk, Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    <T extends ASchwimmer> StartersImportDto starters(InputStream name, AWettkampf<T> wk, Feedback fb)
            throws TableFormatException, TableEntryException, TableException, IOException;

    boolean isSupported(ImportExportTypes type);

    String getName();

    String[] getSuffixes();
}
