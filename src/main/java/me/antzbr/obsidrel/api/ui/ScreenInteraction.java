package me.antzbr.obsidrel.api.ui;

import org.bukkit.entity.Player;

/** Server-validated interaction. The consumer must enforce its own gameplay authorization. */
public record ScreenInteraction(Player player, String screenId, String componentId, int value) {}
