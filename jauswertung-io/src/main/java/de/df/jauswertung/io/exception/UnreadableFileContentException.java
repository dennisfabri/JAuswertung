package de.df.jauswertung.io.exception;

import java.io.IOException;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.mapper.CannotResolveClassException;
import com.thoughtworks.xstream.security.ForbiddenClassException;

/**
 * The content of a file cannot be read, for example because migrating an older format fails. The causes keep the types
 * and stack traces of the original errors but not their messages, which can quote participant data from the file.
 */
public class UnreadableFileContentException extends IOException {

    public UnreadableFileContentException(Throwable cause) {
        super("File content cannot be read", withoutQuotedContent(cause));
    }

    private static Throwable withoutQuotedContent(Throwable t) {
        if (t == null) {
            return null;
        }
        Throwable result = new Exception(describe(t), withoutQuotedContent(t.getCause()));
        result.setStackTrace(t.getStackTrace());
        for (Throwable suppressed : t.getSuppressed()) {
            result.addSuppressed(withoutQuotedContent(suppressed));
        }
        return result;
    }

    private static String describe(Throwable t) {
        String type = t.getClass().getName();
        if (t instanceof CannotResolveClassException || t instanceof ForbiddenClassException) {
            return type + ": " + t.getMessage();
        }
        if (t instanceof ConversionException e) {
            return type + Stream.of("path", "line number", "class", "field").map(key -> detail(e, key))
                    .filter(Objects::nonNull).collect(Collectors.joining(", ", " (", ")"));
        }
        return type;
    }

    private static String detail(ConversionException e, String key) {
        String value = e.get(key);
        return value == null ? null : key + " " + value;
    }
}
