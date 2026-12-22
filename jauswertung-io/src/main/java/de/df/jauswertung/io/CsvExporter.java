package de.df.jauswertung.io;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

import de.df.jauswertung.daten.*;
import de.df.jauswertung.daten.laufliste.OWSelection;
import de.df.jauswertung.gui.util.DataTableUtils;
import de.df.jauswertung.gui.util.DataTableUtils.RegistrationDetails;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.print.PrintUtils;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jauswertung.util.Utils;
import de.df.jauswertung.util.format.StartnumberFormatManager;
import de.df.jutils.gui.jtable.ExtendedTableModel;
import de.df.jutils.util.Feedback;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CsvExporter extends EmptyExporter {

    public static boolean excelmode = true;

    public CsvExporter() {
        // Nothing to do
    }

    @Override
    public String[] getSuffixes() {
        return new String[]{"csv"};
    }

    @Override
    public String getName() {
        return "CSV";
    }

    @Override
    public synchronized <T extends ASchwimmer> boolean results(OutputStream os, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        try {
            TableModel tm = DataTableUtils.results(wk, false, null);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(os, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of results failed", e);
            return false;
        }
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public synchronized <T extends ASchwimmer> boolean registration(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        if (name == null) {
            return false;
        }
        try {
            LinkedList<T> schwimmer = wk.getSchwimmer();
            schwimmer.sort(CompetitionUtils.VERGLEICHER_STARTNUMMER);
            schwimmer.sort(CompetitionUtils.VERGLEICHER_NAME);
            schwimmer.sort(CompetitionUtils.VERGLEICHER_GLIEDERUNG);
            schwimmer.sort(CompetitionUtils.VERGLEICHER_MELDEPUNKTE);
            schwimmer.sort(CompetitionUtils.VERGLEICHER_ALTERSKLASSE);
            ExtendedTableModel tm = DataTableUtils.registration(wk, schwimmer, RegistrationDetails.EVERYTHING, null,
                                                                true, fb);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of registrations failed", e);
            return false;
        }
    }

    @Override
    public synchronized <T extends ASchwimmer> boolean heats(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        if (name == null) {
            return false;
        }

        try {
            TableModel tm = DataTableUtils.heats(wk, fb);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of heats failed", e);
            return false;
        }
    }

    @Override
    public synchronized <T extends ASchwimmer> boolean heatsoverview(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        if (name == null) {
            return false;
        }

        try {
            JTable t = PrintUtils.getLaufuebersichtTable(wk);
            if (t == null) {
                return false;
            }
            TableModel tm = t.getModel();
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of heats overview failed", e);
            return false;
        }
    }

    @Override
    public synchronized <T extends ASchwimmer> boolean referees(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        if (name == null) {
            return false;
        }

        try {
            TableModel tm = DataTableUtils.referees(wk, fb);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of referees failed", e);
            return false;
        }
    }

    @Override
    public synchronized <T extends ASchwimmer> boolean startkarten(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        if (name == null) {
            return false;
        }

        try {
            TableModel tm = DataTableUtils.startkarten(wk, fb);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of start cards failed", e);
            return false;
        }
    }

    @Override
    public boolean isSupported(ImportExportTypes type) {
        return switch (type) {
            case STARTERS, HEAT_LIST, STARTKARTEN, REGISTRATION, RESULTS, REFEREES, TEAM_MEMBERS, BEST_TIMES, ZW_RESULTS, HEATS_OVERVIEW -> true;
            default -> false;
        };
    }

    @Override
    public <T extends ASchwimmer> boolean teammembers(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        try {
            TableModel tm = DataTableUtils.teammembers(wk, fb);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of team members failed", e);
            return false;
        }
    }

    @Override
    public <T extends ASchwimmer> boolean zusatzwertungResults(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        try {
            TableModel tm = DataTableUtils.zusatzwertungResults(wk, null, fb, true, PrintUtils.printZWnames);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of additional scoring results failed", e);
            return false;
        }
    }

    @Override
    public <T extends ASchwimmer> boolean bestezeiten(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        try {
            TableModel tm = DataTableUtils.getSchnellsteZeiten(wk, false);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of best times failed", e);
            return false;
        }
    }

    @Override
    public <T extends ASchwimmer> boolean heattimes(OutputStream name, AWettkampf<T> wk, Feedback fb) {
        if (wk == null) {
            return false;
        }
        try {
            TableModel tm = DataTableUtils.easywkHeattimes(wk);
            if (tm == null) {
                return false;
            }
            CsvUtils.write(name, tm);
            return true;
        } catch (Exception e) {
            log.error("CSV export of heat times failed", e);
            return false;
        }
    }

    @Override
    public <T extends ASchwimmer> boolean starter(OutputStream os, AWettkampf<T> wk, Feedback fb) {
        if (!(wk instanceof MannschaftWettkampf)) {
            return false;
        }
        List<Object[]> data = new ArrayList<>();
        MannschaftWettkampf mwk = (MannschaftWettkampf) wk;
        for (Mannschaft s : mwk.getSchwimmer()) {
            for (int x = 0; x < s.getAK().getDiszAnzahl(); x++) {
                if (s.isDisciplineChosen(x)) {
                    List<String> row = new ArrayList<>();
                    row.add(StartnumberFormatManager.format(s));
                    row.add(s.getName());
                    row.add(I18n.geschlechtToString(s));
                    row.add(s.getAK().getDisziplin(x, s.isMaennlich()).getName());
                    row.add("0");
                    row.add(isStraightFinal(mwk, s.getAKNummer(), x, s.isMaennlich()) ? "true" : "false");
                    int[] starters = s.getStarter(x);
                    for (int starter : starters) {
                        if (starter == 0) {
                            row.add("");
                            continue;
                        }
                        Mannschaftsmitglied mm = s.getMannschaftsmitglied(starter - 1);
                        if (mm != null) {
                            row.add(String.format("%s, %s", mm.getNachname(), mm.getVorname()));
                        } else {
                            row.add("");
                        }
                    }
                    data.add(row.toArray());
                }
            }
        }
        CsvUtils.write(os,
                       new DefaultTableModel(data.toArray(new Object[0][0]),
                                             new String[]{"S#", I18n.get("Name"), I18n.get("Sex"), I18n.get("Discipline"), "round",
                                                     "final",
                                                     "Id1", "Id2", "Id3", "Id4", "Id5", "Id6"}));
        return true;
    }

    private boolean isStraightFinal(MannschaftWettkampf mwk, int akNummer, int disciplineIndex, boolean male) {
        if (!mwk.isHeatBased()) {
            return true;
        }
        return mwk.isFinal(new OWSelection(mwk.getRegelwerk().getAk(akNummer), akNummer, male, disciplineIndex, 0));
    }
}
