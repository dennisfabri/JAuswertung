package de.df.jauswertung.gui.plugins.elektronischezeit;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_PENALTY;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_POINTS_CHANGED;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.SplittableRandom;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import de.df.jauswertung.core.zeiteingabe.ZeiteingabeService;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.PropertyConstants;
import de.df.jauswertung.daten.laufliste.HeatsNumberingScheme;
import de.df.jauswertung.daten.laufliste.Lauf;
import de.df.jauswertung.daten.regelwerk.Disziplin;
import de.df.jauswertung.daten.regelwerk.Strafarten;
import de.df.jauswertung.daten.regelwerk.Strafe;
import de.df.jauswertung.gui.plugins.elektronischezeit.layer.HeatInfo;
import de.df.jauswertung.gui.plugins.elektronischezeit.layer.LaneInfo;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.util.PenaltyUtils;
import de.df.jauswertung.util.SchwimmerUtils;
import de.df.jauswertung.util.valueobjects.TimeStatus;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.plugin.IPlugin;
import de.df.jutils.plugin.IPluginManager;
import org.lisasp.alphatiming.legacy.api.Heat;
import org.lisasp.alphatiming.legacy.api.LaneStatus;

class ETDLRGStrategy<T extends ASchwimmer> implements IETStrategy {

    private final AWettkampf<T> wk;
    private final JFrame parent;
    private final IPluginManager controller;
    private final IPlugin plugin;
    private final ZeiteingabeService zeiteingabe;
    private final long dummySeed;

    public ETDLRGStrategy(IPluginManager controller, IPlugin plugin, JFrame parent, AWettkampf<T> w,
            ZeiteingabeService zeiteingabe, long dummySeed) {
        wk = w;
        this.dummySeed = dummySeed;
        this.zeiteingabe = zeiteingabe;
        this.parent = parent;
        this.controller = controller;
        this.plugin = plugin;
    }

    @Override
    public String getHeatname(int index) {
        Lauf<T> l = wk.getLaufliste().getLaufliste().get(Math.max(0, index));
        HeatsNumberingScheme scheme = wk.getHeatsNumberingScheme();
        return l.getName(scheme);
    }

    @Override
    public HeatMatchingMode isDirectMatching() {
        if (HeatsNumberingScheme.equals(
                wk.getProperty(PropertyConstants.HEATS_NUMBERING_SCHEME),
                HeatsNumberingScheme.Hundreds)) {
            return HeatMatchingMode.HeatModulo1002EventAndHeat;
        }
        LinkedList<Lauf<T>> laufliste = wk.getLaufliste().getLaufliste();
        if (laufliste.getFirst().getLaufnummer() <= 100) {
            return HeatMatchingMode.Heat2Competition;
        }
        for (Lauf<T> lauf : laufliste) {
            if (lauf.getLaufbuchstabe() > 0) {
                return HeatMatchingMode.Heat2Competition;
            }
        }
        return HeatMatchingMode.HeatModulo1002Competition;
    }

    @Override
    public Heat[] generateHeats() {
        HeatsNumberingScheme scheme = wk.getHeatsNumberingScheme();

        Heat[] heats = new Heat[wk.getLaufliste().getLaufliste().size()];
        int x = 0;
        for (Lauf<T> lauf : wk.getLaufliste().getLaufliste()) {
            Heat h = new Heat(lauf.getName(scheme), lauf.getLaufnummer(), lauf.getLaufbuchstabe() + 1);
            SplittableRandom rng = new SplittableRandom(
                    mix(dummySeed + 0x9E3779B97F4A7C15L * (lauf.getLaufnummer() * 32L + lauf.getLaufbuchstabe())));
            for (int y = 0; y < lauf.getBahnen(); y++) {
                generateLane(h, lauf, y, rng);
            }
            heats[x] = h;
            x++;
        }
        return heats;
    }

    /**
     * Every lane draws the same random values, even an empty one, so that the times of the other lanes stay the same
     * when a swimmer is added or removed.
     */
    private void generateLane(Heat h, Lauf<T> lauf, int lane, SplittableRandom rng) {
        boolean withoutTime = rng.nextInt(100) <= 1;
        int count = rng.nextInt(2) + 1;
        double[] values = { rng.nextDouble(), rng.nextDouble() };

        T t = lauf.getSchwimmer(lane);
        if (t == null || withoutTime) {
            return;
        }
        Disziplin disziplin = t.getAK().getDisziplin(lauf.getDisznummer(lane), t.isMaennlich());
        int rec = disziplin == null ? 0 : disziplin.getRec();
        long[] times = new long[count];
        if (rec > 1) {
            for (int z = 0; z < count; z++) {
                times[z] = Math.round(rec * (1 + values[z])) * 10;
            }
            Arrays.sort(times);
        } else {
            long time = 0;
            for (int z = 0; z < count; z++) {
                time += Math.round(values[z] * 3000 + 3000);
                times[z] = time;
            }
        }
        for (long time : times) {
            h.store(lane, time, LaneStatus.OfficialEnd);
        }
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    @Override
    public boolean checkTimes(int index, int[] timesx) {
        Lauf<T> l = wk.getLaufliste().getLaufliste().get(Math.max(0, index));

        for (int x = 0; x < Math.min(l.getBahnen(), timesx.length); x++) {
            T t = l.getSchwimmer(x);
            if (t != null) {
                int disz = l.getDisznummer(x);
                TimeStatus ts = SchwimmerUtils.getTimeStatus(wk.getRegelwerk().getFormelID(), timesx[x],
                        t.getAK().getDisziplin(disz, t.isMaennlich()).getRec());
                switch (ts) {
                case FAST:
                    return false;
                case SLOW:
                    return false;
                case NONE:
                    break;
                case NORMAL:
                    break;
                }
            }
        }
        return true;
    }

    @Override
    public void setTimes(int index, int[] times) {
        Lauf<T> l = wk.getLaufliste().getLaufliste().get(Math.max(0, index));

        boolean empty = true;
        for (int x = 0; x < l.getBahnen(); x++) {
            T t = l.getSchwimmer(x);
            if (t != null) {
                int disz = l.getDisznummer(x);
                if (t.getZeit(disz) > 0) {
                    empty = false;
                    break;
                }
            }
        }
        if (!empty) {
            boolean b = DialogUtils.ask(parent, I18n.get("Question.OverwriteTimes"),
                    I18n.get("Question.OverwriteTimes.Note"));
            if (!b) {
                return;
            }
        }

        if (l.getBahnen() != times.length) {
            int[] tx = new int[l.getBahnen()];
            System.arraycopy(times, 0, tx, 0, Math.min(l.getBahnen(), times.length));
            times = tx;
        }
        for (int x = 0; x < l.getBahnen(); x++) {
            T t = l.getSchwimmer(x);
            int disz = l.getDisznummer(x);
            if (t != null) {
                if (times[x] <= 0) {
                    t.addStrafe(disz, wk.getStrafen().getNichtAngetreten());
                    t.setZeit(disz, 0);
                    SwingUtilities.invokeLater(() -> {
                        controller.sendDataUpdateEvent("SetPenalty", REASON_POINTS_CHANGED | REASON_PENALTY, t,
                                disz, plugin);
                    });
                } else {
                    t.setZeit(disz, times[x]);
                    LinkedList<Strafe> ls = t.getStrafen(disz);
                    ListIterator<Strafe> li = ls.listIterator();
                    while (li.hasNext()) {
                        Strafe s = li.next();
                        if (s.getArt() == Strafarten.NICHT_ANGETRETEN) {
                            li.remove();
                        }
                    }
                    t.setStrafen(disz, ls);
                    SwingUtilities.invokeLater(() -> {
                        controller.sendDataUpdateEvent("SetTime", REASON_POINTS_CHANGED | REASON_PENALTY, t, disz,
                                plugin);
                    });
                }
            }
        }
    }

    @Override
    public void setNoPenalty(int heatnr, int row) {
        @SuppressWarnings("rawtypes")
        Lauf lauf = wk.getLaufliste().getLaufliste().get(heatnr);
        ASchwimmer s = lauf.getSchwimmer(row);
        s.setStrafen(lauf.getDisznummer(row), new LinkedList<>());

        int diszNummer = lauf.getDisznummer(row);

        SwingUtilities.invokeLater(() -> {
            controller.sendDataUpdateEvent("SetPenalty", REASON_POINTS_CHANGED | REASON_PENALTY, s, diszNummer,
                    plugin);
        });

    }

    @Override
    public void setDisqualification(int heatnr, int row) {
        @SuppressWarnings("rawtypes")
        Lauf lauf = wk.getLaufliste().getLaufliste().get(heatnr);
        ASchwimmer s = lauf.getSchwimmer(row);
        s.addStrafe(lauf.getDisznummer(row), Strafe.DISQUALIFIKATION);

        int diszNummer = lauf.getDisznummer(row);

        SwingUtilities.invokeLater(() -> {
            controller.sendDataUpdateEvent("SetPenalty", REASON_POINTS_CHANGED | REASON_PENALTY, s, diszNummer,
                    plugin);
        });
    }

    @Override
    public void setNA(int heatnr, int row) {
        @SuppressWarnings("rawtypes")
        Lauf lauf = wk.getLaufliste().getLaufliste().get(heatnr);
        ASchwimmer s = lauf.getSchwimmer(row);
        s.addStrafe(lauf.getDisznummer(row), Strafe.NICHT_ANGETRETEN);

        int diszNummer = lauf.getDisznummer(row);

        SwingUtilities.invokeLater(() -> {
            controller.sendDataUpdateEvent("SetPenalty", REASON_POINTS_CHANGED | REASON_PENALTY, s, diszNummer,
                    plugin);
        });
    }

    @Override
    public int getTime(int heatnr, int row) {
        @SuppressWarnings("rawtypes")
        Lauf lauf = wk.getLaufliste().getLaufliste().get(heatnr);
        ASchwimmer s = lauf.getSchwimmer(row);
        int diszNummer = lauf.getDisznummer(row);
        return s.getZeit(diszNummer);
    }

    @Override
    public void setTime(int heatnr, int row, int timevalue) {
        @SuppressWarnings("rawtypes")
        Lauf lauf = wk.getLaufliste().getLaufliste().get(heatnr);
        ASchwimmer s = lauf.getSchwimmer(row);
        int diszNummer = lauf.getDisznummer(row);
        zeiteingabe.setZeit(s, diszNummer, timevalue);
    }

    @Override
    public String[] getHeatnames() {
        return wk.getLaufliste().getHeatNames(wk.getHeatsNumberingScheme());
    }

    @Override
    public int getLanecount() {
        return wk.getIntegerProperty(PropertyConstants.HEATS_LANES);
    }

    @Override
    public HeatInfo getHeat(int index) {
        Lauf<T> lauf = wk.getLaufliste().getLaufliste().get(index);

        LaneInfo[] laneinfos = new LaneInfo[lauf.getBahnen()];
        for (int x = 0; x < laneinfos.length; x++) {
            ASchwimmer t = lauf.getSchwimmer(x);
            if (t != null) {
                int disz = lauf.getDisznummer(x);
                String penalty = PenaltyUtils.getPenaltyShortText(t.getAkkumulierteStrafe(disz), t.getAK());
                LaneInfo lane = new LaneInfo(t, t.getZeit(disz), penalty);
                laneinfos[x] = lane;
            }
        }

        HeatInfo heat = new HeatInfo(lauf.getAltersklasse(), lauf.getDisziplin(), 0, lauf.getLaufnummer(),
                lauf.getLaufbuchstabe(), laneinfos);

        return heat;
    }
}
