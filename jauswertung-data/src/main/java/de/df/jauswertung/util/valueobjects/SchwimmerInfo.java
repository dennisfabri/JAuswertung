package de.df.jauswertung.util.valueobjects;

import de.df.jauswertung.daten.ASchwimmer;

import java.util.Objects;

import static java.lang.Math.min;


public class SchwimmerInfo implements Comparable<SchwimmerInfo> {

    private final ASchwimmer schwimmer;
    private final String[] lauf;
    private final String[] bahn;

    public SchwimmerInfo(ASchwimmer s, String[] l) {
        schwimmer = s;
        lauf = l;
        bahn = new String[lauf.length];
        for (int x = 0; x < lauf.length; x++) {
            bahn[x] = "";
        }
    }

    public SchwimmerInfo(ASchwimmer s, String[] sLauf, String[] sBahn) {
        schwimmer = s;
        lauf = sLauf;
        bahn = sBahn;
    }

    public boolean isEmpty() {
        return schwimmer == null;
    }

    @Override
    public int compareTo(SchwimmerInfo s) {
        if (s == null) {
            return 1;
        }
        if (s.lauf == null) {
            return 1;
        }
        if (lauf == null) {
            return -1;
        }
        for (int x = 0; x < min(s.lauf.length, lauf.length); x++) {
            if ((s.lauf[x] == null) && (lauf[x] != null)) {
                return 1;
            }
            if ((s.lauf[x] != null) && (lauf[x] == null)) {
                return -1;
            }
            if ((!lauf[x].equals("-")) && (!s.lauf[x].equals("-"))) {
                int zahl = getHeatDifference(s, x);
                if (zahl == 0) {
                    zahl = lauf[x].length() - s.lauf[x].length();
                    if (zahl == 0) {
                        zahl = lauf[x].compareTo(s.lauf[x]);
                    }
                }
                if (zahl != 0) {
                    return zahl;
                }
            } else {
                if ((!lauf[x].equals("-")) || (!Objects.equals(s.lauf[x], "-"))) {
                    return (lauf[x].equals("-") ? 1 : -1);
                }
            }
        }
        for (int x = 0; x < min(s.lauf.length, lauf.length); x++) {
            if ((!lauf[x].equals("-")) && (!s.lauf[x].equals("-"))) {
                int zahl = getHeatDifference(s, x);
                if (zahl == 0) {
                    zahl = lauf[x].length() - s.lauf[x].length();
                    if (zahl == 0) {
                        zahl = lauf[x].compareTo(s.lauf[x]);
                        if (zahl == 0) {
                            zahl = bahn[x].compareTo(s.bahn[x]);
                        }
                    }
                }
                if (zahl != 0) {
                    return zahl;
                }
            }
        }
        return lauf.length - s.lauf.length;
    }

    public int getStartnummer() {
        return schwimmer.getStartnummer();
    }

    public int getHeatDifference(SchwimmerInfo s, int x) {
        return parseHeatNumber(s.lauf[x]) - parseHeatNumber(s.lauf[x]);
    }

    private int parseHeatNumber(String lauf) {
        try {
            try {
                return Integer.parseInt(lauf.replace("-", ""));
            } catch (RuntimeException re) {
                return Integer.parseInt(lauf.replace("-", "").substring(0, lauf.length() - 1));
            }
        } catch (RuntimeException re) {
            return 0;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof SchwimmerInfo) {
            return compareTo((SchwimmerInfo) o) == 0;
        }
        return false;
    }

    @Override
    public int hashCode() {
        if (schwimmer == null) {
            return 0;
        }
        return schwimmer.hashCode();
    }

    public boolean isSimilar(SchwimmerInfo s) {
        if (s == null) {
            return false;
        }
        if (lauf == null) {
            return false;
        }
        if (s.lauf == null) {
            return false;
        }
        for (int x = 0; x < min(s.lauf.length, lauf.length); x++) {
            if ((s.lauf[x] == null) && (lauf[x] != null)) {
                return false;
            }
            if ((s.lauf[x] != null) && (lauf[x] == null)) {
                return false;
            }
            if ((!lauf[x].equals("-")) && (!s.lauf[x].equals("-"))) {
                int zahl = lauf[x].length() - s.lauf[x].length();
                if (zahl != 0) {
                    return false;
                }
                zahl = lauf[x].compareTo(s.lauf[x]);
                return zahl == 0;
            }
        }
        return (lauf.length - s.lauf.length == 0);
    }

    public String getBahn(int i) {
        return bahn[i];
    }

    public String getLauf(int i) {
        return lauf[i];
    }

    public int getLaufCount() {
        return lauf.length;
    }

    public ASchwimmer getSchwimmer() {
        return schwimmer;
    }
}
