package de.df.jauswertung.gui.plugins.teammembersscan;

import org.apache.commons.lang3.StringUtils;

import de.df.jauswertung.daten.Mannschaft;
import de.df.jauswertung.daten.Mannschaftsmitglied;
import de.df.jauswertung.util.valueobjects.Team;
import de.df.jauswertung.util.valueobjects.Teammember;

enum MannschaftsmitgliederStatus {
    Vollstaendig, Namen, Unvollstaendig;

    /**
     * @param code the scanned team code; members beyond the age group's maximum are not stored in the team, so the
     *             maximum is checked against it
     */
    static MannschaftsmitgliederStatus von(Mannschaft mannschaft, Team code, boolean strikt) {
        if (mannschaft.getMannschaftsmitgliederAnzahl() < mannschaft.getMinMembers()
                || anzahlMitNamen(code) > mannschaft.getMaxMembers()) {
            return Unvollstaendig;
        }
        if (strikt && hatMitgliedMitFehlendenAngaben(mannschaft)) {
            return Namen;
        }
        return Vollstaendig;
    }

    private static int anzahlMitNamen(Team code) {
        int anzahl = 0;
        for (int x = 0; x < code.getMemberCount(); x++) {
            Teammember mitglied = code.getMember(x);
            if (StringUtils.isNotBlank(mitglied.getFirstname()) && StringUtils.isNotBlank(mitglied.getLastname())) {
                anzahl++;
            }
        }
        return anzahl;
    }

    private static boolean hatMitgliedMitFehlendenAngaben(Mannschaft mannschaft) {
        for (int x = 0; x < mannschaft.getMaxMembers(); x++) {
            Mannschaftsmitglied mitglied = mannschaft.getMannschaftsmitglied(x);
            if (mitglied.HasName() && !mitglied.isComplete()) {
                return true;
            }
        }
        return false;
    }
}
