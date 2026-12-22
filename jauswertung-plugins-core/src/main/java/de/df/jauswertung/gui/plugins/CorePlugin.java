package de.df.jauswertung.gui.plugins;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.Optional;

import de.df.jauswertung.core.session.Modellaenderung;
import de.df.jauswertung.core.session.Modellsperre;
import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.EinzelWettkampf;
import de.df.jauswertung.daten.Mannschaft;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitglied;
import de.df.jauswertung.daten.Mannschaftsmitgliedermeldung;
import de.df.jauswertung.daten.Teilnehmer;
import de.df.jauswertung.daten.regelwerk.Strafen;
import de.df.jauswertung.gui.UpdateEventConstants;
import de.df.jauswertung.gui.util.I18n;
import de.df.jauswertung.io.AgeGroupIOUtils;
import de.df.jauswertung.io.InputManager;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.util.CompetitionUtils;
import de.df.jauswertung.util.Utils;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.io.FileLock;
import de.df.jutils.plugin.AFeature;
import de.df.jutils.plugin.UpdateEvent;
import de.df.jutils.util.StringTools;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CorePlugin extends AFeature implements FileCore {

    public enum Filemode {
        Competition, Teammembers
    }

    @SuppressWarnings("rawtypes")
    private AWettkampf wk;
    private String name;
    private Filemode mode = Filemode.Competition;
    private final Modellsperre modellsperre = new Modellsperre();

    public CorePlugin() {
        if (Utils.getPreferences().getBoolean("SingleCompetition", false)) {
            wk = new EinzelWettkampf(AgeGroupIOUtils.getDefaultAKs(true), InputManager.ladeStrafen(null, true));
        } else {
            wk = new MannschaftWettkampf(AgeGroupIOUtils.getDefaultAKs(false), InputManager.ladeStrafen(null, false));
        }
    }

    public void setMode(Filemode mode) {
        if (mode != this.mode) {
            this.mode = mode;
            switch (mode) {
            case Teammembers:
                wk = new MannschaftWettkampf(AgeGroupIOUtils.getDefaultAKs(false),
                        InputManager.ladeStrafen(null, false));
                break;
            case Competition:
                if (Utils.getPreferences().getBoolean("SingleCompetition", false)) {
                    wk = new EinzelWettkampf(AgeGroupIOUtils.getDefaultAKs(true), InputManager.ladeStrafen(null, true));
                } else {
                    wk = new MannschaftWettkampf(AgeGroupIOUtils.getDefaultAKs(false),
                            InputManager.ladeStrafen(null, false));
                }
                break;
            }
        }
    }

    public Date getLastChangedDate() {
        return wk.getLastChangedDate();
    }

    @SuppressWarnings("rawtypes")
    public void setWettkampf(AWettkampf w, boolean neu) {
        setWettkampf(w, neu, "NewCompetition");
    }

    @SuppressWarnings("rawtypes")
    public void setWettkampf(AWettkampf w, boolean neu, String reason) {
        if (w == null) {
            throw new NullPointerException();
        }
        if (wk != w) {
            try (var _ = beginneModellaenderung()) {
                wk = w;
            }
            if (neu) {
                unlock();
                setFilename(null);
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

    @SuppressWarnings("unchecked")
    public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
        return wk;
    }

    /**
     * A copy for work on a background thread, made on the EDT. The caller must not hold a lock that the EDT needs.
     *
     * @return empty if a change is marked and no copy is possible now
     */
    public <T extends ASchwimmer> Optional<AWettkampf<T>> kopiereWettkampf() {
        Optional<AWettkampf<T>> kopie = EDTUtils
                .executeOnEDTwithReturn(() -> modellsperre.kopiere(() -> Utils.copy(this.<T>getWettkampf())));
        return kopie == null ? Optional.empty() : kopie;
    }

    /**
     * Marks a change of the competition on a background thread. The update event is sent after closing.
     */
    public Modellaenderung beginneModellaenderung() {
        return modellsperre.beginneAenderung();
    }

    @SuppressWarnings({ "unchecked" })
    public <T extends ASchwimmer> AWettkampf<T> getFilteredWettkampf() {
        return CompetitionUtils.getFilteredInstance(wk);
    }

    public EinzelWettkampf getEinzelWettkampf() {
        if (wk instanceof EinzelWettkampf) {
            return (EinzelWettkampf) wk;
        }
        return null;
    }

    public MannschaftWettkampf getMannschaftWettkampf() {
        if (wk instanceof EinzelWettkampf) {
            return null;
        }
        return (MannschaftWettkampf) wk;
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
        return wk.getStrafen();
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

    @SuppressWarnings("rawtypes")
    @Override
    public void load(String filename) throws FileLoadException {
        String path = resolve(filename);
        if (isOpenFile(filename)) {
            return;
        }

        FileLock f = lockForLoading(filename, path);
        try {
            AWettkampf w = switch (mode) {
            case Competition -> InputManager.oeffneWettkampf(filename);
            case Teammembers -> oeffneMannschaftsmitglieder(filename);
            };
            setFilename(filename);
            setLock(f);
            wk = w;
        } finally {
            unlockUnlessKept(f);
        }
        getController().sendDataUpdateEvent("Load",
                UpdateEventConstants.REASON_LOAD_WK | UpdateEventConstants.REASON_FILENAME_CHANGED
                        | UpdateEventConstants.REASON_FILTER_SELECTION | UpdateEventConstants.REASON_FILTERS_CHANGED,
                this);
    }

    private static MannschaftWettkampf oeffneMannschaftsmitglieder(String filename) throws FileLoadException {
        MannschaftWettkampf w = InputManager.oeffne(filename, Mannschaftsmitgliedermeldung.class).getWettkampf();
        if (w == null) {
            throw FileLoadException.wrongContent(filename, Mannschaftsmitgliedermeldung.class);
        }
        return w;
    }

    private static String resolve(String filename) throws FileLoadException {
        if (filename == null || filename.isEmpty()) {
            throw FileLoadException.notFound(filename, null);
        }
        try {
            return new File(filename).getCanonicalPath();
        } catch (IOException e) {
            throw FileLoadException.notFound(filename, e);
        }
    }

    public boolean save() {
        boolean result = false;
        switch (mode) {
        case Competition:
            result = OutputManager.speichereWettkampf(name, wk);
            break;
        case Teammembers:
            Mannschaftsmitgliedermeldung mmm = new Mannschaftsmitgliedermeldung((MannschaftWettkampf) wk);
            result = OutputManager.speichereObject(name, mmm);
            break;
        }
        if (result) {
            getController().setChanged(false);
        }
        return result;
    }

    public boolean saveCopyAs(String filename, AWettkampf<?> kopie) {
        if (isOpenFile(filename)) {
            return write(filename, kopie);
        }
        FileLock f = getLock(filename);
        if (f == null) {
            return false;
        }
        try {
            return write(filename, kopie);
        } finally {
            f.unlock();
        }
    }

    private boolean write(String filename, AWettkampf<?> wettkampf) {
        return switch (mode) {
        case Competition -> OutputManager.speichereWettkampf(filename, wettkampf);
        case Teammembers -> OutputManager.speichereObject(filename,
                new Mannschaftsmitgliedermeldung((MannschaftWettkampf) wettkampf));
        };
    }

    public boolean saveAs(String filename) {
        if (isOpenFile(filename)) {
            return save();
        }
        FileLock f = getLock(filename);
        if (f == null) {
            return false;
        }
        try {
            if (!write(filename, wk)) {
                return false;
            }
            setFilename(filename);
            setLock(f);
        } finally {
            unlockUnlessKept(f);
        }
        getController().sendDataUpdateEvent("SaveAs", UpdateEventConstants.REASON_FILENAME_CHANGED, this);
        getController().setChanged(false);
        return true;
    }

    public String getFilename() {
        return name;
    }

    private FileLock lock = null;

    private synchronized void unlock() {
        if (lock != null) {
            lock.unlock();
            lock = null;
        }
    }

    private synchronized void setLock(FileLock lock) {
        unlock();
        this.lock = lock;
    }

    private synchronized void unlockUnlessKept(FileLock f) {
        if (lock != f) {
            f.unlock();
        }
    }

    private static FileLock getLock(String filename) {
        String path = canonicalPath(filename);
        return path == null ? null : lockPath(path);
    }

    private static FileLock lockPath(String path) {
        FileLock lock = new FileLock(StringTools.md5(path));
        return lock.lock() ? lock : null;
    }

    private static FileLock lockForLoading(String filename, String path) throws FileLoadException {
        FileLock lock = new FileLock(StringTools.md5(path));
        return switch (lock.tryLock()) {
        case LOCKED -> lock;
        case HELD_ELSEWHERE -> throw FileLoadException.alreadyOpen(filename);
        case UNAVAILABLE -> throw FileLoadException.notLockable(filename);
        };
    }

    private boolean isOpenFile(String filename) {
        String open = name;
        if ((filename == null) || (open == null)) {
            return false;
        }
        if (filename.equals(open)) {
            return true;
        }
        String path = canonicalPath(filename);
        return (path != null) && path.equals(canonicalPath(open));
    }

    private static String canonicalPath(String filename) {
        if ((filename == null) || filename.isEmpty()) {
            return null;
        }
        try {
            return new File(filename).getCanonicalPath();
        } catch (IOException e) {
            log.warn("Could not resolve the path {}", filename, e);
            return null;
        }
    }

    private void setFilename(String filename) {
        if (filename != null) {
            switch (mode) {
            case Competition:
                if (!filename.toLowerCase().endsWith(".wk")) {
                    throw new IllegalArgumentException("File has to end with .wk but name is " + filename + "!");
                }
                break;
            case Teammembers:
                if (!filename.toLowerCase().endsWith(".wkmm")) {
                    throw new IllegalArgumentException("File has to end with .wkmm but name is " + filename + "!");
                }
                break;
            }
        }
        name = filename;

        String title = (name == null ? "" : name);
        if (title.indexOf(File.separator) >= 0) {
            title = title.substring(title.lastIndexOf(File.separator) + 1);
        }
        getController().setTitle(title);
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        wk.changedNow();
        if ((due.getChangeReason() & UpdateEventConstants.REASON_NEW_WK) > 0) {
            setFilename(null);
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
        unlock();
    }
}