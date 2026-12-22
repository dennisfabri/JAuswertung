package de.df.jauswertung.gui.util;

import java.awt.Toolkit;
import java.awt.Window;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.util.StringTools;

/**
 * Asks the user to confirm implausible times; the check itself is {@link SchwimmerUtils#checkTime(ASchwimmer, int, int)}.
 */
public final class TimeWarnings {

    public static boolean EnableHighPointWarning = true;

    public static boolean EnableHighTimesWarning = false;

    private TimeWarnings() {
        // Not used
    }

    public static boolean checkTimeAndNotify(Window parent, ASchwimmer s, int disz) {
        if (!EnableHighPointWarning) {
            return true;
        }
        return SchwimmerUtils.checkTime(s, disz) || confirmTime(parent, s, s.getZeit(disz));
    }

    /**
     * Asks whether a time faster than the record is correct.
     *
     * @return true if the user confirms the time or the warning is switched off
     */
    public static boolean confirmTime(Window parent, ASchwimmer s, int zeit) {
        if (!EnableHighPointWarning) {
            return true;
        }
        Toolkit.getDefaultToolkit().beep();
        // Off while the dialog is open: the focus change it causes would ask a second time.
        try {
            EnableHighPointWarning = false;
            return DialogUtils.askAndWarn(parent, I18n.get("PointsVeryHigh"),
                                          I18n.get("IsTimeCorrect", s.getName(), StringTools.zeitString(zeit)),
                                          I18n.get("IsTimeCorrect.Note", s.getName(), StringTools.zeitString(zeit)));
        } finally {
            EnableHighPointWarning = true;
        }
    }
}
