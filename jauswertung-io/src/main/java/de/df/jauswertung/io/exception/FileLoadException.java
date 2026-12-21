package de.df.jauswertung.io.exception;

import lombok.Getter;

/** Why a file could not be loaded; the dialog that shows the failure builds the message from this data. */
@Getter
public final class FileLoadException extends Exception {

    public enum Reason {
        NOT_FOUND,
        NO_ACCESS,
        ALREADY_OPEN,
        NOT_LOCKABLE,
        WRONG_CONTENT,
        UNREADABLE
    }

    private final Reason reason;
    private final String file;
    /** The type the file should contain; null unless the content is wrong. */
    private final Class<?> expectedContent;

    private FileLoadException(Reason reason, String file, Class<?> expectedContent, Throwable cause) {
        super(reason + " " + file, cause);
        this.reason = reason;
        this.file = file;
        this.expectedContent = expectedContent;
    }

    public static FileLoadException notFound(String file, Throwable cause) {
        return new FileLoadException(Reason.NOT_FOUND, file, null, cause);
    }

    public static FileLoadException noAccess(String file, Throwable cause) {
        return new FileLoadException(Reason.NO_ACCESS, file, null, cause);
    }

    public static FileLoadException alreadyOpen(String file) {
        return new FileLoadException(Reason.ALREADY_OPEN, file, null, null);
    }

    public static FileLoadException notLockable(String file) {
        return new FileLoadException(Reason.NOT_LOCKABLE, file, null, null);
    }

    public static FileLoadException wrongContent(String file, Class<?> expectedContent) {
        return new FileLoadException(Reason.WRONG_CONTENT, file, expectedContent, null);
    }

    public static FileLoadException unreadable(String file, Throwable cause) {
        return new FileLoadException(Reason.UNREADABLE, file, null, cause);
    }
}
