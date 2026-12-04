package me.antzbr.obsidrel.api.service;

import java.util.List;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import me.antzbr.obsidrel.api.ui.ScreenBindings;
import me.antzbr.obsidrel.api.ui.ScreenRegistration;
import me.antzbr.obsidrel.api.view.ScreenOpenResult;

/**
 * Opt-in visual UI service, revision 6. Use on the server primary thread.
 * Lookup may be empty on older Core versions. The existing inventory and HUD
 * APIs are unchanged. Server and client capability checks still apply.
 */
public interface VisualUiService {
    int REVISION = 6;

    static Optional<VisualUiService> lookup() {
        return Optional.ofNullable(Bukkit.getServicesManager().load(VisualUiService.class));
    }

    default int revision() { return REVISION; }

    /**
     * Register one in-memory screen bundle owned by an enabled Bukkit plugin.
     * Namespace is the lowercase plugin name; all page IDs must use it.
     * Registration is atomic, never overwrites local YAML, and survives Core reload.
     * Call on primary thread. Close the handle to unregister.
     * Revision 4 supports FREE canvas WIDE (256x144); revision 6 supports
     * LARGE (320x180) and XLARGE (384x216) when enabled by the server.
     * Admission quotas are configurable in Core and separate from frame limits.
     * Custom fonts and styles are native YAML fields backed by installed pack assets.
     */
    default ScreenRegistration registerScreens(Plugin owner, String yaml, ScreenBindings bindings) {
        throw new UnsupportedOperationException("Screen registration requires visual UI revision 2");
    }

    /** Register native Advanced HUD definitions; no automatic pack build. */
    default me.antzbr.obsidrel.api.ui.UiResourceRegistration registerAdvancedHuds(Plugin owner,String yaml){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }

    /** Register native world pages. Existing admin panel placement and persistence apply. */
    default me.antzbr.obsidrel.api.ui.UiResourceRegistration registerWorldPages(Plugin owner,String yaml){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }

    /** PNGs keyed by local ID; use returned qualified IDs in native YAML.
     * Revision 6 Core: even 4..384 x 4..216, max 256 KiB per PNG,
     * 40 images per owner, 16 image owners and 64 registered images total.
     * Images larger than 128x64 are Screen-only and automatically tiled; exact dimensions required.
     * Pack synchronization follows Core configuration; remote publication remains explicit. */
    default me.antzbr.obsidrel.api.ui.UiResourceRegistration registerUiImages(Plugin owner,java.util.Map<String,byte[]> pngs){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }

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
