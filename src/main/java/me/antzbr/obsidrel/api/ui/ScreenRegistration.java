package me.antzbr.obsidrel.api.ui;

import java.util.List;

/** Owner-scoped registration. Close on the server primary thread. */
public interface ScreenRegistration extends AutoCloseable {
    String namespace();
    List<String> screenIds();
    boolean active();
    @Override void close();
}
