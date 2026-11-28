package me.antzbr.obsidrel.api.service;

import java.util.List;
import org.bukkit.entity.Player;

/** Experimental Core-local Bukkit service. Call on Paper's primary thread only.
 * Temporary overrides do not mutate a player's persisted preferences.
 * The stable standalone Obsidrel-API contract is intentionally deferred.
 */
public interface AdvancedHudService {
    List<String> ids();
    boolean available(Player player);
    boolean setVisible(Player player,String id,boolean visible);
    boolean clearOverride(Player player,String id);
}
