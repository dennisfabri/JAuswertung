package de.df.jauswertung.util.valueobjects;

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
