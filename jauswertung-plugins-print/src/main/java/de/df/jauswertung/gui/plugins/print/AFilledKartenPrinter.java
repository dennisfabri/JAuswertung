package de.df.jauswertung.gui.plugins.print;

import static de.df.jauswertung.daten.PropertyConstants.HEATS_LANES;

import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.gui.plugins.SessionPlugin;
import de.df.jauswertung.gui.util.*;
import de.df.jauswertung.i18n.I18n;
import de.df.jauswertung.print.PrintUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.print.PageMode;

abstract class AFilledKartenPrinter extends APrinter<AFilledKartenPrinter.Optionen> {

    static final int ALLE_BAHNEN = 0;

    private JComboBox<String> pages;
    private JComboBox<String> bahnen;

    private String text;
    private final boolean bahnauswahl;

    private boolean allheats = true;
    private int minheat = 0;
    private int maxheat = 0;

    AFilledKartenPrinter(IPluginManager pm, SessionPlugin plugin, String text, boolean bahnauswahl) {
        super(pm, plugin, text);
        this.text = text;
        this.bahnauswahl = bahnauswahl;
        initGUI();
    }

    private void initGUI() {
        pages = new JComboBox<>(new String[]{"1", "2", "4"});
        pages.setSelectedIndex(2);

        pages.setEnabled(false);
        setAusgabeMoeglich(false);

        if (bahnauswahl) {
            bahnen = new JComboBox<>();
            bahnen.addItem(I18n.get("AllLanes"));
            bahnen.setEnabled(false);
        }
    }

    @Override
    protected List<JComponent> getBedienelemente() {
        List<JComponent> elemente = new ArrayList<>();
        if (bahnauswahl) {
            elemente.add(bahnen);
        }
        elemente.add(pages);
        elemente.add(new JLabel(I18n.get("PerPage")));
        return elemente;
    }

    @SuppressWarnings("rawtypes")
    private void checkLaufliste() {
        AWettkampf wk = core.getWettkampf();

        boolean b = wk.hasSchwimmer() && wk.hasLaufliste();
        pages.setEnabled(b);
        setAusgabeMoeglich(b);
        if (bahnauswahl) {
            updateBahnen(wk.getIntegerProperty(HEATS_LANES));
            bahnen.setEnabled(b);
        }
    }

    private void updateBahnen(int anzahl) {
        if (anzahl == bahnen.getItemCount() - 1) {
            return;
        }
        int bahn = getBahn();
        bahnen.removeAllItems();
        for (int x = 1; x <= anzahl; x++) {
            bahnen.addItem(I18n.get("LaneNumber", x));
        }
        bahnen.addItem(I18n.get("AllLanes"));
        bahnen.setSelectedIndex(bahn == ALLE_BAHNEN || bahn > anzahl ? anzahl : bahn - 1);
    }

    private int getBahn() {
        if (!bahnauswahl) {
            return ALLE_BAHNEN;
        }
        int index = bahnen.getSelectedIndex();
        return index < 0 || index == bahnen.getItemCount() - 1 ? ALLE_BAHNEN : index + 1;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void dataUpdated(UpdateEvent due, AWettkampf wk, AWettkampf filteredwk) {
        checkLaufliste();
    }

    private PageMode getMode() {
        switch (pages.getSelectedIndex()) {
            case 0:
                return PageMode.ONE_PER_PAGE;
            case 1:
                return PageMode.TWO_PER_PAGE;
            default:
                return PageMode.FOUR_PER_PAGE;
        }
    }

    @SuppressWarnings({"hiding", "rawtypes"})
    protected abstract Printable getPrintable(AWettkampf[] wk, PageMode mode, boolean printEmptyCards, boolean allheats,
                                              int minheat, int maxheat, int bahn);

    <T extends ASchwimmer> boolean setPrintAllHeats(AWettkampf<T> wk) {
        JDetailsDialog<T> details = new JDetailsDialog<>(controller.getWindow(), wk, text);
        EDTUtils.setVisible(details, true);
        if (details.isOk()) {
            allheats = details.printAllHeats();
            minheat = details.getMinHeat();
            maxheat = details.getMaxHeat();
            return true;
        }
        return false;
    }

    @SuppressWarnings("rawtypes")
    record Optionen(AWettkampf[] wettkaempfe, PageMode modus, int bahn, boolean alleLaeufe, int ersterLauf,
            int letzterLauf) {
    }

    @Override
    @SuppressWarnings("rawtypes")
    protected Optionen captureSelection() {
        return new Optionen(new AWettkampf[] { core.getWettkampf() }, getMode(), getBahn(), allheats, minheat, maxheat);
    }

    @Override
    protected void requestSelection(Ausgabe ausgabe, Consumer<Optionen> weiter) {
        AWettkampf<?> wk = core.getWettkampf();
        if (wk.isHeatBased()) {
            waehleRunden(t -> weiter.accept(new Optionen(createCompetitionsFor(t), getMode(), getBahn(), true, 0, 0)));
        } else if (setPrintAllHeats(wk)) {
            weiter.accept(captureSelection());
        }
    }

    @Override
    protected Printable create(Optionen selection) {
        return getPrintable(selection.wettkaempfe(), selection.modus(), PrintUtils.printEmptyCards, selection.alleLaeufe(),
                            selection.ersterLauf(), selection.letzterLauf(), selection.bahn());
    }
}
