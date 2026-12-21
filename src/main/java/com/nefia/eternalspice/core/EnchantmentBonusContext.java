package com.nefia.eternalspice.core;

import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.config.RuleManager;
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

    /**
     * Runs one enchantment-table computation with the player bound on this thread and always
     * restores the previous context. The try/finally is the only place that enters or leaves
     * the context, so even an exception thrown by another mod (or by broken enchantment data)
     * can never leave the thread-local depth stuck above zero and pin the player on the
     * server thread.
     */
    public static void run(Player player, Runnable action) {
        if (player == null) {
            action.run();
            return;
        }
        int depth = DEPTH.get();
        if (depth == 0) PLAYER.set(player);
        DEPTH.set(depth + 1);
        try {
            action.run();
        } finally {
            int remaining = DEPTH.get() - 1;
            if (remaining <= 0) {
                DEPTH.remove();
                PLAYER.remove();
            } else {
                DEPTH.set(remaining);
            }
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
