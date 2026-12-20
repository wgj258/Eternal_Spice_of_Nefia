package com.nefia.eternalspice.player;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Subtle action-bar feedback only: no chat lines, no title overlays and no sounds.
 * Hunger hints are shown once when the player enters a new band (and again next time they
 * re-enter it), not as a permanent repeating tick spam.
 */
public final class ActionBarHints {
    private static final Map<UUID, Integer> LAST_HUNGER_BAND = new HashMap<>();
    private static final Map<UUID, Integer> PRIORITY_MESSAGE_TICK = new HashMap<>();

    private ActionBarHints() {
    }

    /** 0 = no hint; 1 = below 14; 2 = below 12; 3 = below 6. */
    public static int hungerBand(int foodLevel) {
        if (foodLevel < 6) return 3;
        if (foodLevel < 12) return 2;
        if (foodLevel < 14) return 1;
        return 0;
    }

    public static String hungerMessageKey(int band) {
        return switch (band) {
            case 1 -> "message.eternal_spice_of_nefia.hunger.low14";
            case 2 -> "message.eternal_spice_of_nefia.hunger.low12";
            case 3 -> "message.eternal_spice_of_nefia.hunger.low6";
            default -> "";
        };
    }

    public static ChatFormatting hungerColor(int band) {
        return switch (band) {
            case 1 -> ChatFormatting.YELLOW;
            case 2 -> ChatFormatting.GOLD;
            case 3 -> ChatFormatting.RED;
            default -> ChatFormatting.WHITE;
        };
    }

    public static void tick(ServerPlayer player) {
        UUID id = player.getUUID();
        if (player.isSpectator()) {
            LAST_HUNGER_BAND.remove(id);
            return;
        }
        int band = hungerBand(player.getFoodData().getFoodLevel());
        Integer previous = LAST_HUNGER_BAND.put(id, band);
        if (previous != null && previous == band) return;
        // Let a level-up or anorexia warning from the same bite stay visible.
        if (isPriorityTick(player)) return;
        if (band == 0) {
            if (previous != null && previous > 0) {
                player.displayClientMessage(Component.empty(), true);
            }
            return;
        }
        player.displayClientMessage(Component.translatable(hungerMessageKey(band))
                .withStyle(hungerColor(band)), true);
    }

    public static void showLevelUp(ServerPlayer player, MutableComponent message) {
        player.displayClientMessage(message.withStyle(ChatFormatting.GOLD), true);
        markPriority(player);
    }

    public static void showAnorexiaWarning(Player player) {
        player.displayClientMessage(Component.translatable("message.eternal_spice_of_nefia.anorexia")
                .withStyle(ChatFormatting.RED), true);
        markPriority(player);
    }

    private static void markPriority(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            PRIORITY_MESSAGE_TICK.put(serverPlayer.getUUID(), serverPlayer.tickCount);
        }
    }

    private static boolean isPriorityTick(ServerPlayer player) {
        Integer tick = PRIORITY_MESSAGE_TICK.get(player.getUUID());
        return tick != null && tick == player.tickCount;
    }

    public static void forget(UUID id) {
        LAST_HUNGER_BAND.remove(id);
        PRIORITY_MESSAGE_TICK.remove(id);
    }

    public static void clearAll() {
        LAST_HUNGER_BAND.clear();
        PRIORITY_MESSAGE_TICK.clear();
    }
}
