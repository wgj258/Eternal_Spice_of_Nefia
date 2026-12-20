package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.player.PlayerNutrition;
import net.minecraft.world.entity.player.Player;

/**
 * Thread-local player context for vanilla EnchantmentHelper, which otherwise has no
 * player parameter. EnchantmentMenu enters this context while it computes costs/enchantments.
 */
public final class EnchantmentBonusContext {
    private static final ThreadLocal<Player> PLAYER = new ThreadLocal<>();
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private EnchantmentBonusContext() {
    }

    public static void enter(Player player) {
        if (player == null) return;
        int depth = DEPTH.get();
        if (depth == 0) PLAYER.set(player);
        DEPTH.set(depth + 1);
    }

    public static void leave() {
        int depth = DEPTH.get() - 1;
        if (depth <= 0) {
            DEPTH.set(0);
            PLAYER.remove();
        } else {
            DEPTH.set(depth);
        }
    }

    public static int currentBonus() {
        Player player = PLAYER.get();
        if (player == null) return 0;
        Growth growth = RuleManager.current().growth(Nutrient.MAGIC);
        int level = growth.levelFor(PlayerNutrition.getPoints(player)[Nutrient.MAGIC.ordinal()]);
        if (level <= 0) return 0;
        // Enchantment power is an integer in vanilla. Round half-up after multiplying
        // the configured per-level value (0.75 default).
        return (int) Math.floor(level * growth.bonus("enchantment_power") + 0.5D);
    }
}
