package me.antzbr.obsidrel.api.ui;

import java.util.UUID;

/** Notification delivered on the server thread; OPENED means first frame submitted, not client acknowledgement. */
public record ScreenLifecycle(UUID playerId, String screenId, Kind kind, String componentId, int value) {
    public enum Kind { OPENED, CLOSED, INTERACTED }
}
