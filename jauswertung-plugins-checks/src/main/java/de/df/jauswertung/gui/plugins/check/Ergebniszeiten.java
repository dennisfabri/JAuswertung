package de.df.jauswertung.gui.plugins.check;

import java.awt.Window;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.TimeWarnings;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jauswertung.util.valueobjects.TimeStatus;

final class Ergebniszeiten implements Zeitart {

    @Override
    public int getZeit(ASchwimmer s, int disziplin) {
        return s.getZeit(disziplin);
    }

    @Override
    public void setZeit(ASchwimmer s, int disziplin, int zeit) {
        s.setZeit(disziplin, zeit);
    }

    @Override
    public boolean bestaetige(Window parent, ASchwimmer s, int disziplin) {
        return TimeWarnings.checkTimeAndNotify(parent, s, disziplin);
    }

    @Override
    public <T extends ASchwimmer> TimeStatus getStatus(AWettkampf<T> wk, T s, int disziplin) {
        return SchwimmerUtils.getTimeStatus(wk, s, disziplin);
    }

    @Override
    public boolean isGeprueft(AWettkampf<?> wk) {
        return !wk.isHeatBased();
    }

    @Override
    public boolean hatStrafen() {
        return true;
    }
}
