package de.df.jauswertung.gui.plugins;

import java.io.File;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import de.df.jauswertung.core.session.Filemode;
import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.core.session.WettkampfSession;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Mannschaft;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitglied;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.UpdateEventConstants;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.io.AgeGroupIOUtils;
import de.df.jauswertung.io.InputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jauswertung.util.Utils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.plugin.AFeature;
import de.df.jutils.plugin.UpdateEvent;

public class CorePlugin extends AFeature implements FileCore {

    private final WettkampfSession session;

    public CorePlugin() {
        session = new WettkampfSession(neuerWettkampf(Filemode.Competition));
    }

    @SuppressWarnings("rawtypes")
    private static AWettkampf neuerWettkampf(Filemode mode) {
        if (mode == Filemode.Competition && Utils.getPreferences().getBoolean("SingleCompetition", false)) {
            return new EinzelWettkampf(AgeGroupIOUtils.getDefaultAKs(true), InputManager.ladeStrafen(null, true));
        }
        return new MannschaftWettkampf(AgeGroupIOUtils.getDefaultAKs(false), InputManager.ladeStrafen(null, false));
    }

    public void setMode(Filemode mode) {
        if (mode != session.getMode()) {
            session.setMode(mode, neuerWettkampf(mode));
        }
    }

    public Date getLastChangedDate() {
        return session.getWettkampf().getLastChangedDate();
    }

    @SuppressWarnings("rawtypes")
    public void setWettkampf(AWettkampf w, boolean neu) {
        setWettkampf(w, neu, "NewCompetition");
    }

    @SuppressWarnings("rawtypes")
    public void setWettkampf(AWettkampf w, boolean neu, String reason) {
        if (session.setWettkampf(w, neu)) {
            if (neu) {
                zeigeDateiname();
                getController().sendDataUpdateEvent(reason,
                        UpdateEventConstants.REASON_NEW_WK | UpdateEventConstants.REASON_FILENAME_CHANGED
                                | UpdateEventConstants.REASON_FILTER_SELECTION
                                | UpdateEventConstants.REASON_FILTERS_CHANGED,
                        this);
            } else {
                getController().sendDataUpdateEvent(reason,
                        UpdateEventConstants.REASON_LOAD_WK | UpdateEventConstants.REASON_FILTER_SELECTION
                                | UpdateEventConstants.REASON_FILTERS_CHANGED,
                        this);
            }
        }
    }

    public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
        return session.getWettkampf();
    }

    /**
     * A copy for work on a background thread, made on the EDT. The caller must not hold a lock that the EDT needs.
     *
     * @return empty if a change is marked and no copy is possible now
     */
    public <T extends ASchwimmer> Optional<AWettkampf<T>> kopiereWettkampf() {
        Optional<AWettkampf<T>> kopie = EDTUtils.executeOnEDTwithReturn(session::<T>kopiereWettkampf);
        return kopie == null ? Optional.empty() : kopie;
    }

    /**
     * Marks a change of the competition on a background thread. The update event is sent after closing.
     */
    public Modellaenderung beginneModellaenderung() {
        return session.beginneModellaenderung();
    }

    public <T extends ASchwimmer> AWettkampf<T> getFilteredWettkampf() {
        return CompetitionUtils.getFilteredInstance(session.<T>getWettkampf());
    }

    public EinzelWettkampf getEinzelWettkampf() {
        AWettkampf<?> w = session.getWettkampf();
        if (w instanceof EinzelWettkampf ewk) {
            return ewk;
        }
        return null;
    }

    public MannschaftWettkampf getMannschaftWettkampf() {
        AWettkampf<?> w = session.getWettkampf();
        if (w instanceof EinzelWettkampf) {
            return null;
        }
        return (MannschaftWettkampf) w;
    }

    public Teilnehmer addTeilnehmer(String competitorId, String nachname, String vorname, int jahrgang, String gliederung, String qualiebene,
            boolean maennlich, int ak,
            String bemerkung, int sn, double punkte, boolean[] selection, int[] meldezeiten, boolean ausserkonkurrenz) {
        EinzelWettkampf ewk = getEinzelWettkampf();
        String g = ewk.getGliederung(gliederung);
        Teilnehmer tn = ewk.createTeilnehmer(competitorId, nachname, vorname, jahrgang, maennlich, g, ak, bemerkung);
        tn.setMeldepunkte(0, punkte);
        if (selection != null) {
            tn.setDisciplineChoice(selection);
        }
        if (meldezeiten != null) {
            tn.setMeldezeiten(meldezeiten);
        }
        tn.setStartnummer(sn);
        tn.setAusserKonkurrenz(ausserkonkurrenz);
        tn.setQualifikationsebene(qualiebene);
        ewk.addSchwimmer(tn);
        getController().sendDataUpdateEvent("NewPerson",
                UpdateEventConstants.REASON_NEW_TN | UpdateEventConstants.REASON_GLIEDERUNG_CHANGED, tn, null, this);
        return tn;
    }

    public Strafen getStrafen() {
        return session.getWettkampf().getStrafen();
    }

    public Mannschaft addMannschaft(String mannschaftsname, String gliederung, String qualiebene, boolean maennlich,
            int ak, String bemerkung, int sn,
            double punkte, boolean[] selection, int[] meldezeiten, boolean ausserkonkurrenz,
            Mannschaftsmitglied[] members) {
        Mannschaft m = addMannschaftI(mannschaftsname, gliederung, qualiebene, maennlich, ak, bemerkung, sn, punkte,
                selection, meldezeiten, ausserkonkurrenz,
                members);
        getController().sendDataUpdateEvent(
                new UpdateEvent("NewTeam",
                        UpdateEventConstants.REASON_NEW_TN | UpdateEventConstants.REASON_GLIEDERUNG_CHANGED, m, null,
                        this));
        return m;
    }

    public void addMannschaften(String mannschaftsname, int amount, String gliederung, String qualiebene,
            boolean maennlich, int ak, String bemerkung, int sn,
            double punkte, boolean[] selection, int[] meldezeiten, boolean ausserkonkurrenz) {
        for (int x = 1; x <= amount; x++) {
            addMannschaftI(mannschaftsname + " " + x, gliederung, qualiebene, maennlich, ak, bemerkung, sn, punkte,
                    selection, meldezeiten, ausserkonkurrenz,
                    null);
        }
        getController().sendDataUpdateEvent("NewTeam",
                UpdateEventConstants.REASON_NEW_TN | UpdateEventConstants.REASON_GLIEDERUNG_CHANGED, this);
    }

    public Mannschaft addMannschaftI(String mannschaftsname, String gliederung, String qualiebene, boolean maennlich,
            int ak, String bemerkung, int sn,
            double punkte, boolean[] selection, int[] meldezeiten, boolean ausserkonkurrenz,
            Mannschaftsmitglied[] members) {
        MannschaftWettkampf mwk = getMannschaftWettkampf();
        String gl = mwk.getGliederung(gliederung);
        Mannschaft mannschaft = mwk.createMannschaft(mannschaftsname, maennlich, gl, ak, bemerkung);
        mannschaft.setMeldepunkte(0, punkte);
        if (selection != null) {
            mannschaft.setDisciplineChoice(selection);
        }
        if (meldezeiten != null) {
            mannschaft.setMeldezeiten(meldezeiten);
        }
        mannschaft.setQualifikationsebene(qualiebene);
        mannschaft.setStartnummer(sn);
        mannschaft.setAusserKonkurrenz(ausserkonkurrenz);
        if (members != null) {
            for (int i = 0; i < Math.min(mannschaft.getMaxMembers(), members.length); i++) {
                members[i].copyTo(mannschaft.getMannschaftsmitglied(i));
            }
            for (int i = members.length; i < mannschaft.getMaxMembers(); i++) {
                mannschaft.getMannschaftsmitglied(i).clear();
            }
        }

        mwk.addSchwimmer(mannschaft);
        return mannschaft;
    }

    public boolean remove(ASchwimmer[] s) {
        if (s.length == 1) {
            return remove(s[0]);
        }
        StringBuilder text = new StringBuilder();
        if (s.length <= 10) {
            text.append("\n");
            for (ASchwimmer value : s) {
                text.append("\n");
                text.append(value);
            }
            text.append("\n");
        }
        if (DialogUtils.askAndWarn(getController().getWindow(), I18n.get("ConfirmationRequired"),
                I18n.get("ReallyDeleteMultiple", s.length),
                text.toString())) {
            boolean result = false;
            for (ASchwimmer value : s) {
                if (removeI(value)) {
                    result = true;
                }
            }
            if (result) {
                getController()
                        .sendDataUpdateEvent(new UpdateEvent(s[0] instanceof Mannschaft ? "RemoveTeam" : "RemovePerson",
                                UpdateEventConstants.REASON_SWIMMER_DELETED, s, null, this));
            }
            return result;
        }
        return false;
    }

    public boolean remove(ASchwimmer s) {
        if (s instanceof Teilnehmer) {
            return remove((Teilnehmer) s);
        }
        if (s instanceof Mannschaft) {
            return remove((Mannschaft) s);
        }
        return false;
    }

    private boolean removeI(ASchwimmer s) {
        if (s instanceof Teilnehmer) {
            return removeI((Teilnehmer) s);
        }
        if (s instanceof Mannschaft) {
            return removeI((Mannschaft) s);
        }
        return false;
    }

    public boolean remove(Teilnehmer t) {
        if (DialogUtils.askAndWarn(getController().getWindow(), I18n.get("ConfirmationRequired"),
                I18n.get("ReallyDelete", t.getName()),
                I18n.get("ReallyDelete.Note", t.getName()))) {
            boolean result = removeI(t);
            if (result) {
                getController().sendDataUpdateEvent("Remove", UpdateEventConstants.REASON_SWIMMER_DELETED, t, null,
                        this);
            }
            return result;
        }
        return false;
    }

    private boolean removeI(Teilnehmer t) {
        return getEinzelWettkampf().removeSchwimmer(t);
    }

    public boolean remove(Mannschaft m) {
        if (DialogUtils.askAndWarn(getController().getWindow(), I18n.get("ConfirmationRequired"),
                I18n.get("ReallyDelete", m.getName()),
                I18n.get("ReallyDelete.Note", m.getName()))) {
            boolean result = removeI(m);
            if (result) {
                UpdateEvent due = new UpdateEvent("Remove", UpdateEventConstants.REASON_SWIMMER_DELETED, m, null, this);
                getController().sendDataUpdateEvent(due);
            }
            return result;
        }
        return false;
    }

    private boolean removeI(Mannschaft m) {
        return getMannschaftWettkampf().removeSchwimmer(m);
    }

    @Override
    public void load(String filename) throws FileLoadException {
        if (!session.load(filename)) {
            return;
        }
        zeigeDateiname();
        getController().sendDataUpdateEvent("Load",
                UpdateEventConstants.REASON_LOAD_WK | UpdateEventConstants.REASON_FILENAME_CHANGED
                        | UpdateEventConstants.REASON_FILTER_SELECTION | UpdateEventConstants.REASON_FILTERS_CHANGED,
                this);
    }

    @Override
    public boolean save() {
        boolean result = session.save();
        if (result) {
            getController().setChanged(false);
        }
        return result;
    }

    public boolean saveCopyAs(String filename, AWettkampf<?> kopie) {
        return session.saveCopyAs(filename, kopie);
    }

    @Override
    public boolean saveAs(String filename) {
        String bisher = session.getFilename();
        boolean result = session.saveAs(filename);
        if (!result) {
            return false;
        }
        if (!Objects.equals(bisher, session.getFilename())) {
            zeigeDateiname();
            getController().sendDataUpdateEvent("SaveAs", UpdateEventConstants.REASON_FILENAME_CHANGED, this);
        }
        getController().setChanged(false);
        return true;
    }

    @Override
    public String getFilename() {
        return session.getFilename();
    }

    private void zeigeDateiname() {
        String title = (session.getFilename() == null ? "" : session.getFilename());
        if (title.indexOf(File.separator) >= 0) {
            title = title.substring(title.lastIndexOf(File.separator) + 1);
        }
        getController().setTitle(title);
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        session.getWettkampf().changedNow();
        if ((due.getChangeReason() & UpdateEventConstants.REASON_NEW_WK) > 0) {
            session.vergissDateiname();
            zeigeDateiname();
            getController().setChanged(false);
        } else {
            getController().setChanged(true);
        }
        if ((due.getChangeReason() & UpdateEventConstants.REASON_FILENAME_CHANGED) > 0) {
            getController().setChanged(false);
        }
    }

    @Override
    public void shutDown() {
        session.schliesse();
    }
}