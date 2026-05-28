package net.ledok.busylib.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.UUID;

public final class BusyStateEvents {
    private BusyStateEvents() {
    }

    @FunctionalInterface
    public interface Changed {
        void onChanged(UUID playerId, String reason, boolean becameBusy);
    }

    public static final Event<Changed> CHANGED = EventFactory.createArrayBacked(
            Changed.class,
            listeners -> (playerId, reason, becameBusy) -> {
                for (Changed listener : listeners) {
                    listener.onChanged(playerId, reason, becameBusy);
                }
            }
    );
}
