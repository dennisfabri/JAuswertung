package de.df.jauswertung.gui.plugins.check;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.core.zeiteingabe.ZeitpruefungResult;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jauswertung.util.valueobjects.TimeStatus;

final class ErgebniszeitenStrategy implements ZeitartStrategy {

    private final ZeiteingabeService zeiteingabe;

    ErgebniszeitenStrategy(ZeiteingabeService zeiteingabe) {
        this.zeiteingabe = zeiteingabe;
    }

    @Override
    public int getZeit(ASchwimmer s, int disziplin) {
        return s.getZeit(disziplin);
    }

    @Override
    public void setZeit(ASchwimmer s, int disziplin, int zeit) {
        zeiteingabe.setZeit(s, disziplin, zeit);
    }

    @Override
    public boolean istPlausibel(ASchwimmer s, int disziplin) {
        return zeiteingabe.pruefeZeit(s, disziplin, s.getZeit(disziplin)) == ZeitpruefungResult.PLAUSIBEL;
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
