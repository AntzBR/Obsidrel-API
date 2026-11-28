package me.antzbr.obsidrel.api.view;

/** STARTING is an accepted asynchronous camera setup, not proof of client display. */
public record ScreenOpenResult(Status status, String details) {
    public enum Status {
        OPENED, STARTING, INVENTORY_FALLBACK, DISABLED, PLAYER_UNAVAILABLE,
        DENIED, UNKNOWN_SCREEN, HUD_UNAVAILABLE, UNSAFE_POSITION, RENDERER_UNAVAILABLE
    }

    public ScreenOpenResult {
        java.util.Objects.requireNonNull(status);
        details = details == null ? "" : details;
    }

    public boolean accepted() {
        return status == Status.OPENED || status == Status.STARTING || status == Status.INVENTORY_FALLBACK;
    }
}
