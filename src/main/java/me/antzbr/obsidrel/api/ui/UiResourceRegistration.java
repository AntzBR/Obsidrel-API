package me.antzbr.obsidrel.api.ui;

import java.util.List;

/** Owner-scoped resource registration, primary thread only. IDs remain stable until close. */
public interface UiResourceRegistration extends AutoCloseable {
    String namespace();
    List<String> ids();
    boolean active();
    @Override void close();
}
