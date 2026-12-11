package de.df.jauswertung.gui.util;

public class LaufInfo {

    private final String lauf;
    private final String bahn;

    public LaufInfo() {
        lauf = "        ";
        bahn = "        ";
    }

    public LaufInfo(String iLauf, int iBahn) {
        lauf = iLauf;
        bahn = "" + iBahn;
    }

    public String getBahn() {
        return bahn;
    }

    public String getLauf() {
        return lauf;
    }
}
