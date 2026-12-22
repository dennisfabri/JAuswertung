package de.df.jauswertung.gui.plugins;

import de.df.jauswertung.io.exception.FileLoadException;

/**
 * The file operations of a core plugin that {@link AFilePlugin} offers in the file menu.
 */
public interface FileCore {

    /**
     * @throws FileLoadException if the file is not loaded; the open file stays as it is
     */
    void load(String filename) throws FileLoadException;

    boolean save();

    boolean saveAs(String filename);

    String getFilename();
}
