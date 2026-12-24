package de.df.jauswertung.gui.plugins.check;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jauswertung.util.valueobjects.TimeStatus;

final class MeldezeitenStrategy implements ZeitartStrategy {

    @Override
    public int getZeit(ASchwimmer s, int disziplin) {
        return s.getMeldezeit(disziplin);
    }

    @Override
    public void setZeit(ASchwimmer s, int disziplin, int zeit) {
        s.setMeldezeit(disziplin, zeit);
    }

    @Override
    public boolean istPlausibel(ASchwimmer s, int disziplin) {
        return SchwimmerUtils.checkTime(s, disziplin, s.getZeit(disziplin));
    }

    @Override
    public <T extends ASchwimmer> TimeStatus getStatus(AWettkampf<T> wk, T s, int disziplin) {
        return SchwimmerUtils.getRegistrationTimeStatus(wk, s, disziplin);
    }

    @Override
    public boolean isGeprueft(AWettkampf<?> wk) {
        return true;
    }

    @Override
    public boolean hatStrafen() {
        return false;
    }
}
