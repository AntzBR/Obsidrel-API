package me.antzbr.obsidrel.api.ui;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import org.bukkit.entity.Player;

/**
 * Callbacks scoped to the owning screen bundle, never global action/condition registrations.
 * Keys are local IDs. Use action/condition ui:namespace:key and placeholder {ui:namespace:key}.
 * Providers must be fast, side-effect-free for conditions/placeholders, and synchronous.
 */
public record ScreenBindings(Map<String, Predicate<ScreenInteraction>> actions,
                             Map<String, Predicate<Player>> conditions,
                             Map<String, Function<Player,String>> placeholders,
                             Consumer<ScreenLifecycle> lifecycle) {
    public ScreenBindings {
        actions = Map.copyOf(actions);
        conditions = Map.copyOf(conditions);
        placeholders = Map.copyOf(placeholders);
    }
    public static ScreenBindings empty() {
        return new ScreenBindings(Map.of(), Map.of(), Map.of(), null);
    }
}
