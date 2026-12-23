package de.df.jauswertung.gui.plugins.check;

import java.awt.Window;

import de.df.jauswertung.core.zeiteingabe.Zeiteingabe;
import de.df.jauswertung.core.zeiteingabe.Zeitpruefung;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.util.TimeWarnings;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jauswertung.util.valueobjects.TimeStatus;

final class Ergebniszeiten implements Zeitart {

    private final Zeiteingabe zeiteingabe;

    Ergebniszeiten(Zeiteingabe zeiteingabe) {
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
    public boolean bestaetige(Window parent, ASchwimmer s, int disziplin) {
        int zeit = s.getZeit(disziplin);
        return zeiteingabe.pruefeZeit(s, disziplin, zeit) == Zeitpruefung.PLAUSIBEL
                || TimeWarnings.confirmTime(parent, s, zeit);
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

    @Override
    public boolean hasChanged() {
        return false;
    }

    @Override
    public void unsetChanged() {
    }
}
