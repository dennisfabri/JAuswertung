package de.df.jauswertung.core.session;

import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILENAME_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTERS_CHANGED;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_FILTER_SELECTION;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_LOAD_WK;
import static de.df.jauswertung.core.events.UpdateEventConstants.REASON_NEW_WK;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import de.df.jauswertung.daten.ASchwimmer;
import de.df.jauswertung.daten.AWettkampf;
import de.df.jauswertung.daten.MannschaftWettkampf;
import de.df.jauswertung.daten.Mannschaftsmitgliedermeldung;
import de.df.jauswertung.io.InputManager;
import de.df.jauswertung.io.OutputManager;
import de.df.jauswertung.io.exception.FileLoadException;
import de.df.jauswertung.util.Utils;
import de.df.jutils.io.FileLock;
import de.df.jutils.util.StringTools;
import lombok.extern.slf4j.Slf4j;

/**
 * Owner of the current competition: the competition itself, its file and the file's lock, and the marking of changes
 * that keeps copies for background readers consistent.
 */
@Slf4j
public class WettkampfSession {

    @SuppressWarnings("rawtypes")
    private AWettkampf wk;
    private String name;
    private Filemode mode = Filemode.Competition;
    private final ModelLock modelLock = new ModelLock();
    private final ChangeEvents changeEvents;
    private FileLock lock = null;

    public WettkampfSession(AWettkampf<?> wk, ChangeEvents changeEvents) {
        this.wk = wk;
        this.changeEvents = changeEvents;
    }

    public Filemode getMode() {
        return mode;
    }

    /**
     * Switches the kind of file and replaces the competition by an empty one of that kind.
     */
    public void setMode(Filemode mode, AWettkampf<?> empty) {
        this.mode = mode;
        wk = empty;
    }

    @SuppressWarnings("unchecked")
    public <T extends ASchwimmer> AWettkampf<T> getWettkampf() {
        return wk;
    }

    /**
     * @param isNew  a new competition without a file; the lock of the previous file is released
     * @param reason name of the change that is published
     * @return false if the competition is already the current one
     */
    public boolean setWettkampf(AWettkampf<?> w, boolean isNew, String reason) {
        if (w == null) {
            throw new NullPointerException();
        }
        if (wk == w) {
            return false;
        }
        try (var _ = startModelChange()) {
            wk = w;
        }
        if (isNew) {
            unlock();
            setFilename(null);
            changeEvents.publish(reason,
                    REASON_NEW_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED);
        } else {
            changeEvents.publish(reason, REASON_LOAD_WK | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED);
        }
        return true;
    }

    /**
     * @return empty if a change is marked and no copy is possible now
     */
    public <T extends ASchwimmer> Optional<AWettkampf<T>> copyWettkampf() {
        return modelLock.copy(() -> Utils.copy(this.<T>getWettkampf()));
    }

    /**
     * Marks a change of the competition on a background thread. The update event is sent after closing.
     */
    public ModelChange startModelChange() {
        return modelLock.startChange();
    }

    /**
     * @return false if the file is already the open one, in any spelling
     * @throws FileLoadException if the file is not loaded; the open file stays as it is
     */
    @SuppressWarnings("rawtypes")
    public boolean load(String filename) throws FileLoadException {
        String path = resolve(filename);
        if (isOpenFile(filename)) {
            return false;
        }

        FileLock f = lockForLoading(filename, path);
        try {
            AWettkampf w = switch (mode) {
            case Competition -> InputManager.oeffneWettkampf(filename);
            case Teammembers -> loadMannschaftsmitglieder(filename);
            };
            setFilename(filename);
            setLock(f);
            wk = w;
        } finally {
            unlockUnlessKept(f);
        }
        changeEvents.publish("Load",
                REASON_LOAD_WK | REASON_FILENAME_CHANGED | REASON_FILTER_SELECTION | REASON_FILTERS_CHANGED);
        return true;
    }

    private static MannschaftWettkampf loadMannschaftsmitglieder(String filename) throws FileLoadException {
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
        return write(name, wk);
    }

    public boolean saveCopyAs(String filename, AWettkampf<?> copy) {
        if (isOpenFile(filename)) {
            return write(filename, copy);
        }
        FileLock f = getLock(filename);
        if (f == null) {
            return false;
        }
        try {
            return write(filename, copy);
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

    /**
     * Saves into the open file if the name denotes it in any spelling; otherwise the saved file becomes the open one.
     *
     * @throws IllegalArgumentException if the name does not end with the extension of the file mode; the open file and
     *             its lock stay as they are
     */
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
        changeEvents.publish("SaveAs", REASON_FILENAME_CHANGED);
        return true;
    }

    public String getFilename() {
        return name;
    }

    /**
     * The competition is no longer tied to its file; the lock stays until another file is opened or saved.
     */
    public void forgetFilename() {
        setFilename(null);
    }

    /**
     * Releases the lock of the open file.
     */
    public void close() {
        unlock();
    }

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
    }
}
