package de.df.jauswertung.io.util;

import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitgliedermeldung;
import de.df.jauswertung.daten.kampfrichter.KampfrichterVerwaltung;
import de.df.jauswertung.daten.regelwerk.Regelwerk;
import de.df.jauswertung.daten.veranstaltung.Veranstaltung;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.io.exception.FileLoadException;

/** The sentence that names the reason of a failed load in a dialog. */
public final class FileLoadErrorText {

    private FileLoadErrorText() {
    }

    public static String describe(FileLoadException e) {
        return switch (e.getReason()) {
            case NOT_FOUND -> I18n.get("OpenFailed.NotFound");
            case NO_ACCESS -> I18n.get("OpenFailed.NoAccess");
            case ALREADY_OPEN -> I18n.get("OpenFailed.AlreadyOpen");
            case NOT_LOCKABLE -> I18n.get("OpenFailed.NotLockable");
            case WRONG_CONTENT -> wrongContent(e.getExpectedContent());
            case UNREADABLE -> I18n.get("OpenFailed.Unreadable");
        };
    }

    private static String wrongContent(Class<?> expected) {
        if (expected == AWettkampf.class) {
            return I18n.get("OpenFailed.NoCompetition");
        }
        if (expected == Mannschaftsmitgliedermeldung.class) {
            return I18n.get("OpenFailed.NoTeammembers");
        }
        if (expected == Veranstaltung.class) {
            return I18n.get("OpenFailed.NoVeranstaltung");
        }
        if (expected == KampfrichterVerwaltung.class) {
            return I18n.get("OpenFailed.NoReferees");
        }
        if (expected == Regelwerk.class) {
            return I18n.get("OpenFailed.NoRulebook");
        }
        throw new IllegalArgumentException("No text for the content " + expected);
    }
}
