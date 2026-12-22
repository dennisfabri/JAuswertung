package de.df.jauswertung.core.session;

/**
 * Where the session and the use cases publish a change of the current competition; the plugin layer turns it into an
 * update event.
 */
@FunctionalInterface
public interface ChangeEvents {

    /**
     * @param reason     name of the change, passed on as the text of the update event
     * @param reasonBits reason bits from {@link de.df.jauswertung.core.events.UpdateEventConstants}
     */
    void publish(String reason, long reasonBits);
}
