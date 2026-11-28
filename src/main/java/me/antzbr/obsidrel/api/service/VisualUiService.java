package me.antzbr.obsidrel.api.service;

import java.util.List;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import me.antzbr.obsidrel.api.view.ScreenOpenResult;

/**
 * Opt-in visual UI service, revision 1. Use on the server primary thread.
 * Lookup may be empty on older Core versions. The existing inventory and HUD
 * APIs are unchanged. Server and client capability checks still apply.
 */
public interface VisualUiService {
    int REVISION = 1;

    static Optional<VisualUiService> lookup() {
        return Optional.ofNullable(Bukkit.getServicesManager().load(VisualUiService.class));
    }

    default int revision() { return REVISION; }

    List<String> screenIds();

    /** Opens a configured screen without silently opening an inventory fallback. */
    ScreenOpenResult openScreen(Player player, String id);

    /** Current non-editor screen ID; includes an accepted but still attaching session. */
    Optional<String> activeScreen(Player player);

    /** Closes an existing screen, not the player's HUD editor or unrelated inventory. */
    boolean closeScreen(Player player);

    List<String> advancedHudIds();
    boolean advancedHudAvailable(Player player);
    boolean setAdvancedHudVisible(Player player, String id, boolean visible);
    boolean clearAdvancedHudOverride(Player player, String id);

    boolean worldUiEnabled();
    List<String> worldPageIds();
    List<String> worldPanelIds();
}
