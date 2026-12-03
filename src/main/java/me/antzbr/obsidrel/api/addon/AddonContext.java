package me.antzbr.obsidrel.api.addon;

import java.nio.file.Path;
import java.util.function.Function;
import java.util.logging.Logger;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitTask;

import me.antzbr.obsidrel.api.ObsidrelAPI;
import me.antzbr.obsidrel.api.extension.ActionStepHandler;
import me.antzbr.obsidrel.api.extension.ItemMechanicHandler;
import me.antzbr.obsidrel.api.importer.SourceImporterProvider;

public interface AddonContext {

    ObsidrelAPI api();

    AddonDescriptor descriptor();

    default String id() {
        return descriptor().id();
    }

    default String version() {
        return descriptor().version();
    }

    default boolean isAddonEnabled(String addonId) {
        return api().addons().isEnabled(addonId);
    }

    AddonServiceRegistry services();

    Path dataDirectory();

    Logger logger();

    <T> AddonRegistration registerService(Class<T> type, T service);

    AddonRegistration registerSourceImporter(SourceImporterProvider provider);

    AddonRegistration registerActionStep(String type, ActionStepHandler handler);

    AddonRegistration registerItemMechanic(String type, ItemMechanicHandler handler);

    AddonRegistration registerPlaceholder(String id, Function<Player, String> provider);

    /** Native addon registrations use namespace addon-<descriptor id>, released by this context. */
    default me.antzbr.obsidrel.api.ui.ScreenRegistration registerScreens(String yaml,me.antzbr.obsidrel.api.ui.ScreenBindings bindings){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }
    default me.antzbr.obsidrel.api.ui.UiResourceRegistration registerAdvancedHuds(String yaml){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }
    default me.antzbr.obsidrel.api.ui.UiResourceRegistration registerWorldPages(String yaml){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }
    /** Revision 6 supports tiled Screen images up to 384x216; Core image quotas and pack policy apply. */
    default me.antzbr.obsidrel.api.ui.UiResourceRegistration registerUiImages(java.util.Map<String,byte[]> pngs){
        throw new UnsupportedOperationException("Visual UI revision 3 required");
    }

    AddonRegistration registerListener(Listener listener);

    AddonRegistration registerTask(BukkitTask task);

    AddonRegistration track(AutoCloseable resource);
}
